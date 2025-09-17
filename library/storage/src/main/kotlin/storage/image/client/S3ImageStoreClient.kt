package storage.image.client

import io.github.oshai.kotlinlogging.KotlinLogging
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest
import storage.image.client.dto.ImageGetPreSignedObjectUrlArgs
import storage.image.client.dto.ImagePutObjectArgs
import storage.image.client.dto.ImageRemoveObjectArgs
import storage.image.client.dto.ImageWriteResponse
import storage.image.client.dto.toS3DeleteObjectRequest
import storage.image.client.dto.toS3GetObjectRequest
import storage.image.client.dto.toS3PutObjectRequest
import java.time.Duration

class S3ImageStoreClient(
    private val s3Client: S3Client,
    private val region: String,
) : ImageStoreClient {
    private val log = KotlinLogging.logger {}

    private val s3Presigner by lazy {
        S3Presigner
            .builder()
            .region(Region.of(region))
            .build()
    }

    override fun getPreSignedObjectUrl(args: ImageGetPreSignedObjectUrlArgs): String? {
        try {
            val getObjectRequest = args.toS3GetObjectRequest()

            val presignRequest =
                GetObjectPresignRequest
                    .builder()
                    .signatureDuration(Duration.ofMinutes(15)) // Default 15 minutes
                    .getObjectRequest(getObjectRequest)
                    .build()

            val presignedRequest: PresignedGetObjectRequest = s3Presigner.presignGetObject(presignRequest)
            return presignedRequest.url().toString()
        } catch (e: Exception) {
            log.debug { "Failed to get presigned url for object: ${args.imagePath}" }
            log.warn { e.message }
            log.warn { e.stackTraceToString() }
            return null
        }
    }

    override fun removeObject(args: ImageRemoveObjectArgs): Boolean {
        try {
            val deleteRequest = args.toS3DeleteObjectRequest()
            s3Client.deleteObject(deleteRequest)
            return true
        } catch (e: Exception) {
            log.debug { "Failed to remove object: ${args.imagePath}" }
            log.warn { e.message }
            log.warn { e.stackTraceToString() }
            return false
        }
    }

    override fun putObject(args: ImagePutObjectArgs): ImageWriteResponse? {
        try {
            val putObjectRequest = args.toS3PutObjectRequest()
            val requestBody = RequestBody.fromInputStream(args.stream, args.objectSize)

            val response = s3Client.putObject(putObjectRequest, requestBody)

            return ImageWriteResponse(
                args.bucket,
                region,
                args.imagePath,
                response.eTag() ?: "",
                response.versionId() ?: "",
            )
        } catch (e: Exception) {
            log.debug { "Failed to put object: ${args.imagePath}" }
            log.warn { e.message }
            log.warn { e.stackTraceToString() }
            return null
        }
    }
}