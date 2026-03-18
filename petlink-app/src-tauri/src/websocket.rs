use futures_util::StreamExt;
use std::sync::Mutex;
use std::time::Duration;
use tauri::{AppHandle, Emitter};
use tokio::sync::watch;
use tokio_tungstenite::{connect_async, tungstenite::Message};

/// 全局停止信号发送端；替换时自动取消上一个连接
static WS_STOP_TX: Mutex<Option<watch::Sender<bool>>> = Mutex::new(None);

/// 建立 WebSocket 连接，断线后按指数退避自动重连
#[tauri::command]
pub async fn connect_ws(app: AppHandle, user_id: String, pair_id: String) {
    stop_existing();

    let (stop_tx, mut stop_rx) = watch::channel(false);
    *WS_STOP_TX.lock().unwrap() = Some(stop_tx);

    let url = format!(
        "ws://localhost:8080/ws?userId={}&pairId={}",
        user_id, pair_id
    );

    tauri::async_runtime::spawn(async move {
        // 退避间隔：2s 4s 8s 16s 30s，之后固定 30s
        const DELAYS: &[u64] = &[2, 4, 8, 16, 30];
        let mut attempt = 0usize;

        'outer: loop {
            // 连接前检查是否已停止
            if *stop_rx.borrow() {
                break;
            }

            // 发起连接（可被停止信号取消）
            let connect_result = tokio::select! {
                _ = stop_rx.changed() => break 'outer,
                r = connect_async(&url) => r,
            };

            match connect_result {
                Ok((ws_stream, _)) => {
                    eprintln!("[WS] connected: {url}");
                    attempt = 0; // 成功连接后重置退避计数

                    let (_, mut read) = ws_stream.split();

                    loop {
                        tokio::select! {
                            _ = stop_rx.changed() => break 'outer,
                            msg = read.next() => match msg {
                                Some(Ok(Message::Text(text))) => {
                                    let _ = app.emit("ws-message", text.to_string());
                                }
                                Some(Ok(_)) => {} // Ping / Pong / Binary，忽略
                                _ => {
                                    // 连接断开，进入重连流程
                                    eprintln!("[WS] disconnected, will reconnect…");
                                    break;
                                }
                            },
                        }
                    }
                }
                Err(e) => {
                    eprintln!("[WS] connect error: {e}");
                }
            }

            // 等待退避间隔再重连
            let secs = DELAYS.get(attempt).copied().unwrap_or(30);
            attempt = (attempt + 1).min(DELAYS.len());
            eprintln!("[WS] retry in {secs}s (attempt {attempt})");

            tokio::select! {
                _ = stop_rx.changed() => break 'outer,
                _ = tokio::time::sleep(Duration::from_secs(secs)) => {}
            }
        }

        eprintln!("[WS] loop exited");
    });
}

/// 断开当前 WebSocket 连接
#[tauri::command]
pub fn disconnect_ws() {
    stop_existing();
}

fn stop_existing() {
    if let Some(tx) = WS_STOP_TX.lock().unwrap().take() {
        let _ = tx.send(true);
    }
}
