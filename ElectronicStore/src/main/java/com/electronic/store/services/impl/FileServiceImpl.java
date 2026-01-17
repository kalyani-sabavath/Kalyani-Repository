package com.electronic.store.services.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.electronic.store.exceptions.BadApiRequestException;
import com.electronic.store.services.FileService;

@Service
public class FileServiceImpl implements FileService{
	
	Logger logger=LoggerFactory.getLogger(FileServiceImpl.class);

	@Override
	public String uploadFile(MultipartFile file, String path) throws IOException {
		
		
		String originalFilename = file.getOriginalFilename();
		logger.info("Original File Name : {} " ,originalFilename);
		String fileName = UUID.randomUUID().toString();
		String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
		String fileNameWithExtension=fileName+extension;
		logger.info("New FileName is : {} " ,fileNameWithExtension);
		
		String fullPathWithFileName=path+fileNameWithExtension;
		
		if(extension.equalsIgnoreCase(".png") || extension.equalsIgnoreCase(".jpg") || extension.equalsIgnoreCase(".jpeg")) {
			
			//file save
			
			logger.info("path is : {}" +path);
			
			File folder=new File(path);
			
			if(!folder.exists()) {
				//create folder
				logger.info("creating folder");
				folder.mkdirs();
			}
			logger.info("folder is: {}" +folder);
			
			//upload
			
			Files.copy(file.getInputStream(), Paths.get(fullPathWithFileName));
			
			return fileNameWithExtension;
			
			
		}else {
			
			throw new BadApiRequestException("File with this " +extension +" not allowed");
		}
		
	}

	@Override
	public InputStream getResource(String path, String Imagename) throws IOException {
		
		String fullPath=path+Imagename;
		logger.info("full Path is : {}" ,fullPath);
		InputStream inputStream=new FileInputStream(fullPath);
		logger.info("input stream is : {}",inputStream);
		return inputStream;
	}

}

/*InputStream is a stream that brings data INTO your program.(Stream:Pipe:flow of data)
 * OutputStream: Data goes OUT  -> Write -> Program → Destination
 * InputStream : Data comes IN ->Read - >Source → Program
 * 
 * */
