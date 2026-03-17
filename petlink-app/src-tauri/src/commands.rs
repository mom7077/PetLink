use tauri::AppHandle;
use tauri_plugin_store::StoreExt;
use uuid::Uuid;

const STORE_FILE: &str = "petlink.json";
const KEY_USER_ID: &str = "userId";
const KEY_PAIR_ID: &str = "pairId";

/// 获取本地 userId，不存在则自动生成并持久化
#[tauri::command]
pub fn get_user_id(app: AppHandle) -> Result<String, String> {
    let store = app.store(STORE_FILE).map_err(|e| e.to_string())?;

    if let Some(value) = store.get(KEY_USER_ID) {
        if let Some(id) = value.as_str() {
            return Ok(id.to_string());
        }
    }

    let new_id = Uuid::new_v4().to_string();
    store.set(KEY_USER_ID, new_id.clone());
    store.save().map_err(|e| e.to_string())?;
    Ok(new_id)
}

/// 获取已保存的 pairId，未配对时返回 None
#[tauri::command]
pub fn get_pair_id(app: AppHandle) -> Result<Option<String>, String> {
    let store = app.store(STORE_FILE).map_err(|e| e.to_string())?;
    let pair_id = store
        .get(KEY_PAIR_ID)
        .and_then(|v| v.as_str().map(|s| s.to_string()));
    Ok(pair_id)
}

/// 保存 pairId（配对成功后调用）
#[tauri::command]
pub fn set_pair_id(app: AppHandle, pair_id: String) -> Result<(), String> {
    let store = app.store(STORE_FILE).map_err(|e| e.to_string())?;
    store.set(KEY_PAIR_ID, pair_id);
    store.save().map_err(|e| e.to_string())?;
    Ok(())
}

/// 清除 pairId（解除配对时调用）
#[tauri::command]
pub fn clear_pair_id(app: AppHandle) -> Result<(), String> {
    let store = app.store(STORE_FILE).map_err(|e| e.to_string())?;
    store.delete(KEY_PAIR_ID);
    store.save().map_err(|e| e.to_string())?;
    Ok(())
}
