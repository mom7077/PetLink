use tauri::{AppHandle, Manager};

/// 接收前端传来的 RGBA 原始字节（width × height × 4），更新托盘图标。
/// 使用 RGBA 而非 PNG，省去编解码，直接构造 Image。
#[tauri::command]
pub fn set_tray_icon(
    app: AppHandle,
    icon_data: Vec<u8>,
    width: u32,
    height: u32,
) -> Result<(), String> {
    eprintln!("[tray] set_tray_icon called: {}x{}, {} bytes", width, height, icon_data.len());
    let image = tauri::image::Image::new_owned(icon_data, width, height);
    let tray = app
        .tray_by_id("main")
        .ok_or_else(|| "tray 'main' not found".to_string())?;
    eprintln!("[tray] tray found, setting icon");
    tray.set_icon_as_template(false)
        .map_err(|e| e.to_string())?;
    let result = tray.set_icon(Some(image)).map_err(|e| e.to_string());
    eprintln!("[tray] set_icon result: {:?}", result);
    result
}
