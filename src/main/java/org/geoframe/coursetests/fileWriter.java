package org.geoframe.coursetests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class fileWriter {

	
	private Path path ;
	
	public fileWriter(String filePath) {
	     path = Path.of(filePath);
		
	}
	public void writeString(String stringToWrite) throws IOException {
	Files.writeString(path,  stringToWrite);
	}

	public void appendString(String stringToAppend) throws IOException {
		Files.writeString(path, stringToAppend, StandardOpenOption.APPEND);
		
	}
	
	
	
}
