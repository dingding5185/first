package cn.jacksonz.pwa.twa.dingdingjz;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

@CapacitorPlugin(name = "ShareTarget")
public class ShareTargetPlugin extends Plugin {
    private static final String TAG = "ShareTargetPlugin";

    @PluginMethod
    public void getSharedImage(PluginCall call) {
        Log.d(TAG, "📷 [ShareTargetPlugin] getSharedImage方法被调用");
        
        try {
            // 从MainActivity获取分享的图片URI
            MainActivity mainActivity = (MainActivity) getActivity();
            if (mainActivity != null && mainActivity.getSharedImageUri() != null) {
                Uri imageUri = mainActivity.getSharedImageUri();
                Log.d(TAG, "📷 [ShareTargetPlugin] 获取到分享图片URI: " + imageUri.toString());
                
                // 处理图片
                String processedImagePath = processSharedImage(imageUri);
                
                if (processedImagePath != null) {
                    JSObject result = new JSObject();
                    result.put("success", true);
                    result.put("imagePath", processedImagePath);
                    result.put("originalUri", imageUri.toString());
                    
                    Log.d(TAG, "✅ [ShareTargetPlugin] 图片处理成功: " + processedImagePath);
                    call.resolve(result);
                } else {
                    Log.e(TAG, "❌ [ShareTargetPlugin] 图片处理失败");
                    call.reject("Failed to process shared image");
                }
            } else {
                Log.d(TAG, "⚠️ [ShareTargetPlugin] 没有可用的分享图片");
                JSObject result = new JSObject();
                result.put("success", false);
                result.put("message", "No shared image available");
                call.resolve(result);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ [ShareTargetPlugin] 处理分享图片时出错", e);
            call.reject("Error processing shared image: " + e.getMessage());
        }
    }

    @PluginMethod
    public void clearSharedImage(PluginCall call) {
        Log.d(TAG, "🧹 [ShareTargetPlugin] clearSharedImage方法被调用");
        
        try {
            MainActivity mainActivity = (MainActivity) getActivity();
            if (mainActivity != null) {
                mainActivity.clearSharedImageUri();
                Log.d(TAG, "✅ [ShareTargetPlugin] 已清除分享图片URI");
            }
            
            JSObject result = new JSObject();
            result.put("success", true);
            call.resolve(result);
        } catch (Exception e) {
            Log.e(TAG, "❌ [ShareTargetPlugin] 清除分享图片时出错", e);
            call.reject("Error clearing shared image: " + e.getMessage());
        }
    }

    /**
     * 处理分享的图片，将其复制到应用私有目录
     */
    private String processSharedImage(Uri imageUri) {
        try {
            Context context = getContext();
            ContentResolver contentResolver = context.getContentResolver();
            
            // 创建临时文件
            File outputDir = context.getCacheDir();
            File outputFile = File.createTempFile("shared_image_", ".jpg", outputDir);
            
            // 复制文件内容
            try (InputStream inputStream = contentResolver.openInputStream(imageUri);
                 FileOutputStream outputStream = new FileOutputStream(outputFile)) {
                
                if (inputStream == null) {
                    Log.e(TAG, "❌ [ShareTargetPlugin] 无法打开输入流");
                    return null;
                }
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                
                Log.d(TAG, "✅ [ShareTargetPlugin] 图片已复制到: " + outputFile.getAbsolutePath());
                return outputFile.getAbsolutePath();
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ [ShareTargetPlugin] 处理图片时出错", e);
            return null;
        }
    }
}