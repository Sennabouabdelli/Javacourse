package org.geoframe.coursetests;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hortonmachine.HM;
import org.hortonmachine.gears.utils.crs.HMCrsTransformer;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

public class Exo1 {

	public void printAsterisks() {
		var n = 10;
		var m = 5;
		for (int linenum = 0; linenum < n; linenum++) {
			String asterisks = "*";

			for (int colnum = 0; colnum < m; colnum++) {
				asterisks = asterisks + "*";
			}
			System.out.println(asterisks);
		}

	}

	public void sentenceCreator() {
		var words1 = List.of("Lorem", "dolor", "amet", "consectetur", "elit", "sed", "eiusmod", "incididunt", "labore",
				"dolore", "aliqua");
		String[] words2 = { "ipsum", "sit", ",", "adipiscing", ",", "do", "tempor", "ut", "et", "magna", "." };
		String sentence = "";
		for (int i = 0; i < words1.size(); i++) {
			String word1 = words1.get(i);
			String word2 = words2[i];
			sentence = sentence + word1 + " " + word2 + " ";
		}
		System.out.println(sentence);

	}

	public void dictionaryMadness() {
		var who = Map.of("Daisy", 11, "Joe", 201, "Will", 23, "Hanna", 44);

		var what = Map.of(44, "runs", 11, "dreams", 201, "plays", 23, "walks");

		var where = Map.of(44, "totown.", 11, "inherbed.", 201, "inthelivingroom.", 23, "upthemountain.");
		for (var whoEntry : who.entrySet()) {
			String name = whoEntry.getKey();
			int actionCode = whoEntry.getValue();
			String action = what.get(actionCode);
			String location = where.get(actionCode);
			System.out.println(name + " " + action + " " + location);

		}
	}

	public void stationSummary() throws IOException {
		var filePath = "/home/senna/SennaWork/Java_course/data25052026/data/stations.txt";
		var heightIndex = 5;
		var fReader = new fileReader(filePath);
		var lines = fReader.readLatinLines();
//		System.out.println(lines.get(0));

		var pathExtract = filePath.split("/");

		System.out.println("File info :" + " " + pathExtract[pathExtract.length - 1]);
		System.out.println("=========================");
		int StationsCount = 0;
		double heightSum = 0;
		for (String line : lines) {
			line = line.trim();
			if (line.isEmpty() || line.startsWith("#")) {
//				System.out.println("found empy line ");
				continue;
			} else {
				StationsCount++;
				// extract the height
				var lineSplit = line.split(",");
				var valueString = lineSplit[heightIndex].trim();
				var height = Double.parseDouble(valueString);
				heightSum = (heightSum + height);

//				System.out.println(height);
//				break;
			}
		}
		System.out.println("stations count :" + StationsCount);
		double avg = heightSum / StationsCount;
		System.out.println("height average:" + (int) avg);
		System.out.println("height average: %.2f".formatted(avg));

//		var split = string.split(";");
//		System.out.println(split[2]);
//		var trimmedString = string.trim();

	}

	private void analyseTrees() throws IOException {
		var filePath = "/home/senna/SennaWork/Java_course/data25052026/data/trees.csv";
		var fReader = new fileReader(filePath);
		var lines = fReader.readLatinLines();
//		System.out.println(lines.get(0));
		var plotAndCountMap = new HashMap<String, Integer>();
		int lineIndex = 0;
		for (String line : lines) {
			if (lineIndex > 0) {
				String[] lineSplit = line.split(";");
				var plotNum = lineSplit[1];
				var treesCountForThatPlot = plotAndCountMap.getOrDefault(plotNum, 0);
				treesCountForThatPlot++;
				plotAndCountMap.put(plotNum, treesCountForThatPlot);
			}
			lineIndex++;
		}
		var xList = new ArrayList<String>();
		var yList = new ArrayList<Integer>();
		System.out.println("Plots and tress count");
		for (var entry : plotAndCountMap.entrySet()) {
//			System.out.println("Plot " + entry.getKey() + ": " + entry.getValue() + " trees");
			xList.add(entry.getKey());
			yList.add(entry.getValue());

		}
		var optionsMap = Map.of("title", "Trees per plot", "xlabel", "Plot Number", "ylabel", " trees Number", "width",
				800, "height", 800

		);
//		HM.histogram(optionsMap, xList, yList);

//------------------------------------------------------------------------------------
		var plot = 428;
		var diamHeightData = new ArrayList<List<Double>>();
		for (int i = 0; i < lines.size(); i++) {
			if (i > 0) {
				var line = lines.get(i);
				String[] lineSplit = line.split(";");
				String plotNum = lineSplit[1];
				if (Integer.parseInt(plotNum) == plot) {
					double diameter = Double.parseDouble(lineSplit[5]);
					double height = Double.parseDouble(lineSplit[6]);
					List<Double> dataPair = List.of(diameter, height);
					diamHeightData.add(dataPair);
					System.out.println(diameter + " / " + height);
				}
			}
//			break;
		}
		var optionsMap2 = Map.of("title", "Diam vs Height of plot " + plot, "xlabel", "Diameter", "ylabel", "Height",
				"dolines", List.of(false), "doshapes", List.of(true), "series", List.of("Diam vs Height"), "colors",
				List.of("#0000FF") // blue color
		);
		HM.scatterPlot(optionsMap2, List.of(diamHeightData));

//		HM.scatterPlot(optionsMap, data);
	}

	private void stationInRadius() throws Exception {
		var centerPointLon = 11.34999;
		var centerPointLat = 46.49809;
		var radiusKm = 20.0;
		var gf = new GeometryFactory();
		Point point4326 = gf.createPoint(new Coordinate(centerPointLon, centerPointLat));
		var transformer =new HMCrsTransformer("EPSG:4326","EPSG:32632", true, false);
		var point32632 = transformer.transform(point4326);
		var buffer32632= point32632.buffer(radiusKm*1000);
		
		var filePath = "/home/senna/SennaWork/Java_course/data25052026/data/stations.txt";
		var fReader = new fileReader(filePath);
		var lines = fReader.readLines();
		for (String line : lines) {
			line = line.trim();
			if (!line.startsWith("#") && !line.isEmpty()) {
				String[] split = line.split(",");
				String name = split[1];
				String latString = split[3];
				String lonString = split[4];
				double latitude = Utilities.degreedToDecimal(latString);
				double longitude = Utilities.degreedToDecimal(lonString);
				Point stationPoint4326 = gf.createPoint(new Coordinate(longitude,latitude));
				var stationPoint32632=transformer.transform(stationPoint4326);
				if (buffer32632.intersects(stationPoint32632)) {
					double distance = point32632.distance(stationPoint32632)/1000;
					System.out.println("stat "+name+": "+stationPoint4326+" distance [km]:"+distance);
				}
				
				
//				break;
			}

		}

	}

	public static void main(String[] args) throws Exception {
		Exo1 exo1 = new Exo1();
//		exo1.printAsterisks();
//		exo1.sentenceCreator();
//		exo1.dictionaryMadness();
//		exo1.stationSummary();
//		exo1.analyseTrees();
		exo1.stationInRadius();
	}

}
