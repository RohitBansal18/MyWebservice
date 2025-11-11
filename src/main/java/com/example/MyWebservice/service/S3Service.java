package com.example.MyWebservice.service;

import com.amazonaws.AmazonClientException;
import com.amazonaws.AmazonServiceException;
import com.amazonaws.event.ProgressListener;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import com.amazonaws.services.s3.transfer.TransferManager;
import com.amazonaws.services.s3.transfer.TransferManagerBuilder;
import com.amazonaws.services.s3.transfer.Upload;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.util.List;

@Service
public class S3Service {

    private final AmazonS3 s3Client;
    private final String bucketName;
    // A TransferManager handles large file uploads efficiently using multipart upload
    private final TransferManager transferManager;

    // Use constructor injection for all dependencies
    @Autowired
    public S3Service(AmazonS3 s3Client, @Value("${aws.s3.bucket-name}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        // Initialize TransferManager using the injected AmazonS3 client.
        // It uses a default thread pool and part size appropriate for large uploads.
        this.transferManager = TransferManagerBuilder.standard()
                .withS3Client(s3Client)
                .build();
    }

    public void uploadFile(String key, InputStream inputStream, ObjectMetadata metadata) {
        s3Client.putObject(bucketName, key, inputStream, metadata);
    }

    public S3Object downloadFile(String key) {
        return s3Client.getObject(bucketName, key);
    }

    /**
     * Lists all objects in the S3 bucket and prints their keys to the console.
     * @return A list of S3ObjectSummary representing the objects in the bucket.
     */
    public List<S3ObjectSummary> listObjects() {
        // Use listObjectsV2 to handle buckets with a large number of objects (pagination)
        ListObjectsV2Result result = s3Client.listObjectsV2(bucketName);
        List<S3ObjectSummary> objects = result.getObjectSummaries();

        System.out.println("Objects in bucket '" + bucketName + "':");
        for (S3ObjectSummary objectSummary : objects) {
            System.out.println("Key: " + objectSummary.getKey() + ", Size: " + objectSummary.getSize() + " bytes");
        }

        return objects;
    }

    /**
     * Uploads a large file to S3 using TransferManager for performance and fault tolerance.
     * The method blocks until the transfer is complete.
     *
     * @param key The destination key (object name) in the S3 bucket.
     * @param file The file to upload.
     * @throws AmazonServiceException
     * @throws AmazonClientException
     * @throws InterruptedException
     */
    public void uploadLargeFile(String key, File file) throws AmazonServiceException, AmazonClientException, InterruptedException {
        System.out.println("Starting large file upload for key: " + key);

        // The upload method returns immediately, and the upload happens in the background.
        // TransferManager automatically uses multipart uploads for large files.
        Upload upload = transferManager.upload(bucketName, key, file);

        // Optional: Add a progress listener
        upload.addProgressListener((ProgressListener) progressEvent -> {
            // Can update UI or log progress here
            System.out.println("Transfer progress: " + (int)upload.getProgress().getPercentTransferred() + "% complete.");
        });

        // Wait for the upload to complete. This is a blocking call in this implementation.
        upload.waitForCompletion();
        System.out.println("Large file upload complete for key: " + key);
    }

    @PostConstruct
    public void listObjectsOnStartup() {
        System.out.println("--- Starting S3 object listing on application startup ---");

        try {
            // Use listObjectsV2Result for modern listing
            ListObjectsV2Result result = s3Client.listObjectsV2(bucketName);
            List<S3ObjectSummary> objects = result.getObjectSummaries();

            if (objects.isEmpty()) {
                System.out.println("Bucket " + bucketName + " is empty.");
            } else {
                System.out.println("Objects in bucket " + bucketName + ":");
                for (S3ObjectSummary os : objects) {
                    System.out.println("  - " + os.getKey() + " (Size: " + os.getSize() + " bytes)");
                }
            }

            System.out.println("--- S3 object listing complete ---");

        } catch (Exception e) {
            System.err.println("Error listing S3 bucket objects on startup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Shuts down the TransferManager's internal thread pool when the Spring context closes.
     */
    @PreDestroy
    public void shutdownTransferManager() {
        System.out.println("Shutting down S3 TransferManager...");
        if (transferManager != null) {
            transferManager.shutdownNow();
        }
    }
}
