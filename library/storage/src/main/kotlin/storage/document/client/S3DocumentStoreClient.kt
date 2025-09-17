package storage.document.client

import io.github.oshai.kotlinlogging.KotlinLogging
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import storage.document.client.dto.DocumentGetPreSignedObjectUrlArgs
import storage.document.client.dto.DocumentPutObjectArgs
import storage.document.client.dto.DocumentWriteResponse
import storage.document.client.dto.toS3GetObjectRequest
import storage.document.client.dto.toS3PutObjectRequest
import java.time.Duration

class S3DocumentStoreClient(
    private val s3Client: S3Client,
    private val region: String,
) : DocumentStoreClient {
    private val log = KotlinLogging.logger {}

    private val s3Presigner by lazy {
        S3Presigner
            .builder()
            .region(Region.of(region))
            .build()
    }

    override fun getPreSignedObjectUrl(args: DocumentGetPreSignedObjectUrlArgs): String? {
        try {
            val getObjectRequest = args.toS3GetObjectRequest()

            val presignRequest =
                GetObjectPresignRequest
                    .builder()
                    .signatureDuration(Duration.ofMinutes(15))
                    .getObjectRequest(getObjectRequest)
                    .build()

            val presignedRequest = s3Presigner.presignGetObject(presignRequest)
            return presignedRequest.url().toString()
        } catch (e: Exception) {
            log.debug { "Failed to get presigned url for object: ${args.imagePath}" }
            log.warn { e.message }
            log.warn { e.stackTraceToString() }
            return null
        }
    }

    override fun putObject(args: DocumentPutObjectArgs): DocumentWriteResponse? {
        try {
            val putObjectRequest = args.toS3PutObjectRequest()
            val requestBody = RequestBody.fromInputStream(args.stream, args.objectSize)

            val response = s3Client.putObject(putObjectRequest, requestBody)

            return DocumentWriteResponse(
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