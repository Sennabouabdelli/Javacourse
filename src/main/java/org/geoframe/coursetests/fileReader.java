package org.geoframe.coursetests;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class fileReader {
	
	private Path path;

	public fileReader(String filePath) throws IOException {
		path= Path.of(filePath);
		File file = path.toFile();
		if(!file.exists()) {
			throw new IOException("The file: "+file.getName()+" does NOT exist.");
		}
	}
	 
		public String readString() throws IOException {
			return Files.readString(path);
		}
		
		public List<String> readLines() throws IOException {
			return Files.readAllLines(path);
		}
		public List<String> readLatinLines() throws IOException {
			return Files.readAllLines(path, StandardCharsets.ISO_8859_1);
		}
		

		
}
	

