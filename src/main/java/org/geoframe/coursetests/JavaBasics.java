package org.geoframe.coursetests;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;


public class JavaBasics {

	public JavaBasics() {
		
//		System.out.println("Hello Constructor");
	}
	private void stringTests() {
//		System.out.println("Hello strings");
//		String complexString = 
//				"""
//			I write
//			quotes ''
//			here
//				""";
//		System.out.println(complexString);	
		
		String name = "Senna";
		int age = 32;
		double height= 1.69;
		boolean isMale = false;
		
		String myTemplate = "Hi, my name is %s and I am %d, %.3f and Iam male == %b.";
		System.out.println(myTemplate.formatted(name,age,height,isMale));
	}
	private void conditionalTests(int a, int b) {
		if (a < 15 && b>10 ) {
			System.out.println("a < 15 && b>10");
			
		} else if(a<15 || b>10) {
			System.out.println(" a<15 || b>10 ");
			
		} else {
			System.out.println(" No condition met");
			
		}
	}
	private void notableStringMethods() {
		var string = "A nice string; andsome more; \nA new line   ";
		
//		System.out.println("starts with a "+string.startsWith("a"));
//		System.out.println("ends with a "+string.endsWith("line"));
//				
//		var trimmedString = string.trim();
//		System.out.println("Trimmed string ends with 'line' :"+ trimmedString.endsWith("line"));
//		System.out.println("Trimmed string with 'some more' :"+ trimmedString.contains("some more"));
//		System.out.println(string.equals("a nice string"));
//		System.out.println(string==("a nice string")); // do not use it
		
//		var split = string.split(";");
//		
//		System.out.println(split[2]);
//		System.out.println(String.join("|", split));
//		
//		var replacedString = string.replaceAll("\n","");
//
//		System.out.println(replacedString.toLowerCase());
//		
//		System.out.println(string.substring(0,4));
//		
//		System.out.println(string.substring(8));

		
		String intString = "42";
		String doubleString = "3.14";
		int intValue = Integer.parseInt(intString);
		double doubleValue = Double.parseDouble(doubleString);

		System.out.println(intValue +10);
		System.out.println(intValue *2);

	}
	
	public void arrayTests() {
		String[] cities = { "Merano", "Bolzano", "Trento"};
//		System.out.println(cities[0]);
//		System.out.println(cities[cities.length-1]);
		for (String city:cities) {
			System.out.println(city);
		}
		for (int i = 0; i < cities.length; i++) {
			System.out.println("City "+i+": "+cities[i]);
		}
		
		String[] testArray= new String[5];
		testArray[0] = "something";
		testArray[6] =" something out of bounds";
	}
	
	private void listTests() {
		
		var myList = new ArrayList<String>(2_000_000);
		myList.add("Merano");
		myList.add("Bolzano");
		myList.add("Trento");
		
//		myList.remove("Merano");
		System.out.println(myList);
//		myList.remove(0);
//		System.out.println(myList);
		
		for (String item : myList) {
			System.out.println(item);
		}
		
		for (int i = 0; i < myList.size(); i++) {
			System.out.println("City "+i+" :"+ myList.get(i));
		}

		var immutableList = List.of(" merano","bolzano", "trento");
		System.out.println(String.join("@@@", immutableList));
		
	}
	
	private void dictionarieTests() {
		var townsProvincesMap = new HashMap< String, String>(
		Map.of(
				"merano", "BZ",
				"bolzano", "BZ",
				"trento", "TN"
				)
		);
		System.out.println(townsProvincesMap);
		System.out.println(townsProvincesMap.get("merano"));
		System.out.println(townsProvincesMap.get("bou"));
		System.out.println(townsProvincesMap.getOrDefault("bou","BL"));

		townsProvincesMap.put("postdam", "BR");
		townsProvincesMap.remove("postdam");
		System.out.println(townsProvincesMap);
		
		for (var entry : townsProvincesMap.entrySet()) {
			System.out.println("Town: "+entry.getKey()+", Province: "+entry.getValue());
		}

	}
	
	public static void main(String[] args) throws IOException {
//		System.out.println("Hello world");

//		JavaBasics jb= new JavaBasics();
//		jb.stringTests();
//		jb.conditionalTests(14, 11);
//		jb.notableStringMethods();
//		jb.arrayTests();
//		jb.listTests();
//		jb.dictionarieTests();
		String path= "/home/senna/SennaWork/Java_course/output_java/test.txt";
		String readPath= "/home/senna/SennaWork/Java_course/output_java/test.txt";

		var fWriter= new fileWriter(path);
		var content= """ 
				header line of file
				first line of file
				second line of file
				""";
		fWriter.writeString(content);
		fWriter.appendString("** this is the last line **");

		
		
		var fReader= new fileReader(readPath);
		System.out.println(fReader.readString());
		

	}
}
