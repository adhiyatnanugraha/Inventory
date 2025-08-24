package com.sayurbox.backend.service;

import java.io.File;
import java.util.List;

import com.amazonaws.services.s3.model.Bucket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CannedAccessControlList;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.sayurbox.backend.util.Constants;

@Service
public class AwsService {
	private static final Logger LOGGER = LoggerFactory.getLogger(AwsService.class);

	@Autowired
	private AmazonS3 amazonS3Client;

	public List<Bucket> getListBucket(){
		List<Bucket> buckets = amazonS3Client.listBuckets();
		LOGGER.info("bucket list at S3:{}", buckets);
		return buckets;
	}

	public String uploadFileToS3bucket(String s3Path, File file, String bucketName) {

		for (var i = 0; i < Constants.RETRY_COUNT; i++) {
			try {
				amazonS3Client.putObject(
						new PutObjectRequest(bucketName, s3Path, file).withCannedAcl(CannedAccessControlList.PublicRead));
				var url = amazonS3Client.getUrl(bucketName, s3Path);
				LOGGER.info("uploaded url:{}", url);
				if(url != null) {
					return url.toString();
				}
			} catch (Exception e) {
				LOGGER.error("Exception while uploading file to S3:{}", e.getMessage());
			}
		}
		return null;
	}

	public S3Object downloadFileFromS3bucket(String s3Path, String bucketName) {
		for (var i = 0; i < Constants.RETRY_COUNT; i++) {
			try {
				return amazonS3Client.getObject(bucketName, s3Path);
			} catch (Exception e) {
				LOGGER.error("Exception while downloading file from S3:{}", e.getMessage());
			}
		}
		return null;
	}

	public void deleteFileFromS3bucket(String s3Path, String bucketName) {
		for (var i = 0; i < Constants.RETRY_COUNT; i++) {
			try {
				amazonS3Client.deleteObject(bucketName, s3Path);
			} catch (Exception e) {
				LOGGER.error("Exception while deleting file from S3:{}", e.getMessage());
			}
		}
	}

}
