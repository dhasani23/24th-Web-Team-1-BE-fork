package storage.document.client.dto

import org.apache.http.entity.ContentType
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import java.io.InputStream

fun DocumentGetPreSignedObjectUrlArgs.toS3GetObjectRequest(): GetObjectRequest =
    GetObjectRequest
        .builder()
        .bucket(this.bucket)
        .key(this.imagePath)
        .build()

fun DocumentRemoveObjectArgs.toS3DeleteObjectRequest(): DeleteObjectRequest =
    DeleteObjectRequest
        .builder()
        .bucket(this.bucket)
        .key(this.imagePath)
        .build()

fun DocumentPutObjectArgs.toS3PutObjectRequest(): PutObjectRequest =
    PutObjectRequest
        .builder()
        .bucket(this.bucket)
        .key(this.imagePath)
        .contentType(this.contentType.toString())
        .contentLength(this.objectSize)
        .build()

data class DocumentGetPreSignedObjectUrlArgs(
    val bucket: String,
    val imagePath: String,
    val method: String,
)

data class DocumentPutObjectArgs(
    val bucket: String,
    val imagePath: String,
    val stream: InputStream,
    val objectSize: Long,
    val partSize: Long,
    val contentType: ContentType = ContentType.IMAGE_JPEG,
)

data class DocumentRemoveObjectArgs(
    val bucket: String,
    val imagePath: String,
)