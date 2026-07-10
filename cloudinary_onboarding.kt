import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import com.cloudinary.Transformation

fun main() {
    // 1. Configure Cloudinary
    // Using inline credentials as requested for this onboarding flow
    val cloudinary = Cloudinary(mapOf(
        "cloud_name" to "dmkf4khnr",
        "api_key" to "148193942751511",
        "api_secret" to "YvLCVv_zNKiKQoxspAM2cxVAPh4",
        "upload_preset" to "safeher evidence"
    ))
    println("Step 1: Configuring Cloudinary... Done.")
    println("Step 2: Uploading sample image to Cloudinary...")

    try {
        // 2. Upload an image
        // We upload a sample image from Cloudinary's demo domain
        val uploadResult = cloudinary.uploader().upload(
            "https://res.cloudinary.com/demo/image/upload/sample.jpg",
            ObjectUtils.asMap("upload_preset", "safeher evidence")
        )
        
        val secureUrl = uploadResult["secure_url"] as String
        val publicId = uploadResult["public_id"] as String
        
        println("Secure URL: $secureUrl")
        println("Public ID: $publicId")

        // 3. Get image details
        println("\nStep 3: Fetching image metadata...")
        val details = cloudinary.api().resource(publicId, ObjectUtils.emptyMap())
        println("Width: ${details["width"]}px")
        println("Height: ${details["height"]}px")
        println("Format: ${details["format"]}")
        println("File Size: ${details["bytes"]} bytes")

        // 4. Transform the image
        println("\nStep 4: Generating optimized transformation...")
        val transformedUrl = cloudinary.url()
            .transformation(Transformation()
                .fetchFormat("auto") // f_auto: Automatically chooses the best format (e.g., WebP/AVIF) for the browser
                .quality("auto")    // q_auto: Automatically compresses the image while maintaining visual quality
            )
            .generate(publicId)

        println("\nDone! Click link below to see optimized version of the image. Check the size and the format.")
        println(transformedUrl)
        
    } catch (e: Exception) {
        println("\nAn error occurred during the process:")
        println(e.message)
        e.printStackTrace()
    }
}
