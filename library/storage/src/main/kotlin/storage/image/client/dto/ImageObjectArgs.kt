package storage.image.client.dto

import org.apache.http.entity.ContentType
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import java.io.InputStream

fun ImageGetPreSignedObjectUrlArgs.toS3GetObjectRequest(): GetObjectRequest =
    GetObjectRequest
        .builder()
        .bucket(this.bucket)
        .key(this.imagePath)
        .build()

fun ImageRemoveObjectArgs.toS3DeleteObjectRequest(): DeleteObjectRequest =
    DeleteObjectRequest
        .builder()
        .bucket(this.bucket)
        .key(this.imagePath)
        .build()

fun ImagePutObjectArgs.toS3PutObjectRequest(): PutObjectRequest =
    PutObjectRequest
        .builder()
        .bucket(this.bucket)
        .key(this.imagePath)
        .contentType(this.contentType.toString())
        .contentLength(this.objectSize)
        .build()

data class ImageGetPreSignedObjectUrlArgs(
    val bucket: String,
    val imagePath: String,
    val method: String,
)

data class ImagePutObjectArgs(
    val bucket: String,
    val imagePath: String,
    val stream: InputStream,
    val objectSize: Long,
    val partSize: Long,
    val contentType: ContentType = ContentType.IMAGE_JPEG,
)

data class ImageRemoveObjectArgs(
    val bucket: String,
    val imagePath: String,
)