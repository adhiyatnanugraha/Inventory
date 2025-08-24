package com.sayurbox.backend.service;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.s3.model.Bucket;
import com.sayurbox.backend.config.InvConfig;
import com.sayurbox.backend.config.PropertyConfig;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadService extends BaseService {
	@Autowired
	private InvConfig invConfig;

	@Autowired
	private PropertyConfig propertyConfiguration;

	@Autowired
	private AwsService awsService;

	public List<String> uploadMultipleFiles(List<MultipartFile> files, String s3FilePath) {
		List<String> urls = new ArrayList<>();
		if (files != null) {
			files.forEach(multipartFile -> {
				var file = Utilities.convertMultiPartFileToFile(multipartFile);
				logger.info("file upload:{}",file);
				String uniqueFileName = s3FilePath + "/" + multipartFile.getOriginalFilename();
				String url = awsService.uploadFileToS3bucket(uniqueFileName, file,propertyConfig.getS3BucketNameKey());

				logger.info("url filename:{}",url);
				if(url!=null) urls.add(url);
				if(!file.delete()) logger.info("File is Not Deleted");
			});
		}else{
			logger.info("upload files empty");
		}
		return urls;
	}

	public String uploadFile(MultipartFile uploadFile, String s3FilePath) {
		String urlResponse = null;
		if (uploadFile != null) {
			var file = Utilities.convertMultiPartFileToFile(uploadFile);
			logger.info("file upload:{}",file);
			String uniqueFileName = s3FilePath + "/" + uploadFile.getOriginalFilename();
			logger.info("filename:{}",uniqueFileName);
			String url = awsService.uploadFileToS3bucket(uniqueFileName, file,propertyConfig.getS3BucketNameKey());
			logger.info("url filename:{}",url);
			if(url != null) urlResponse = url;
			if(!file.delete()) logger.info("File is Not Deleted");
		}else{
			logger.info("upload files empty");
		}
		return urlResponse;
	}

	public List<Bucket> getListBucket(){
		return awsService.getListBucket();
	}
}
