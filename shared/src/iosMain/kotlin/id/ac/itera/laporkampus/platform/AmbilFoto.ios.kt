@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
package id.ac.itera.laporkampus.platform

import androidx.compose.runtime.*
import kotlinx.cinterop.*
import platform.Foundation.NSData
import platform.UIKit.*
import platform.darwin.NSObject
import platform.posix.memcpy

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit, pesan: (String) -> Unit): () -> Unit {
    val hasilTerbaru by rememberUpdatedState(hasil)
    val pesanTerbaru by rememberUpdatedState(pesan)
    val delegate = remember {
        object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
            override fun imagePickerController(picker: UIImagePickerController, didFinishPickingMediaWithInfo: Map<Any?, *>) {
                val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                val data: NSData? = image?.let { UIImageJPEGRepresentation(it, 0.85) }
                if (data != null && data.length <= (5 * 1024 * 1024).toULong()) {
                    val bytes = ByteArray(data.length.toInt())
                    if (bytes.isNotEmpty()) bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
                    hasilTerbaru(bytes)
                } else pesanTerbaru("Pilih foto maksimal 5 MB. Form tetap dapat dikirim tanpa foto.")
                picker.dismissViewControllerAnimated(true, null)
            }
            override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                picker.dismissViewControllerAnimated(true, null)
            }
        }
    }
    return {
        var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
        while (controller?.presentedViewController != null) controller = controller?.presentedViewController
        if (controller == null) pesanTerbaru("Pemilih foto belum tersedia.")
        else controller?.presentViewController(UIImagePickerController().apply {
            sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
            this.delegate = delegate
        }, true, null)
    }
}
