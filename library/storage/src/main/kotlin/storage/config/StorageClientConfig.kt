package storage.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import java.net.URI

@Configuration
class StorageClientConfig(
    @Value("\${storage.url}") val url: String,
    @Value("\${storage.access-key}") val accessKey: String,
    @Value("\${storage.secret-key}") val secretKey: String,
    @Value("\${storage.region}") val region: String,
) {
    @Profile("!prd")
    @Bean
    fun localS3StorageClient(): S3Client {
        val credentials = AwsBasicCredentials.create(accessKey, secretKey)

        return S3Client
            .builder()
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .region(Region.of(region))
            .endpointOverride(URI.create(url))
            .build()
    }

    @Profile("prd")
    @Bean
    fun prdS3StorageClient(): S3Client {
        val credentials = AwsBasicCredentials.create(accessKey, secretKey)

        return S3Client
            .builder()
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .region(Region.of(region))
            .build()
    }
}