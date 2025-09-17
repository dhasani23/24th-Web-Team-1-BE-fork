tasks.getByName("bootJar") {
    enabled = false
}

tasks.getByName("jar") {
    enabled = true
}

dependencies {
    /** aws - s3 */
    implementation("software.amazon.awssdk:s3:${DependencyVersion.AWS_SDK_V2}")
    implementation("software.amazon.awssdk:s3-transfer-manager:${DependencyVersion.AWS_SDK_V2}")
    implementation("software.amazon.awssdk:auth:${DependencyVersion.AWS_SDK_V2}")

    /** Apache HTTP Client for ContentType */
    implementation("org.apache.httpcomponents:httpclient:4.5.14")
}