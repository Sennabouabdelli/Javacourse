package org.geoframe.coursetests;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.geotools.api.feature.Property;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.filter.Filter;
import org.geotools.data.DataUtilities;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.hortonmachine.gears.io.vectorreader.OmsVectorReader;
import org.hortonmachine.gears.io.vectorwriter.OmsVectorWriter;
import org.hortonmachine.gears.utils.features.HMFeatureBuilder;
import org.hortonmachine.gears.utils.filter.HMFilter;
import org.hortonmachine.gears.utils.style.HMStyle;
import org.hortonmachine.gui.utils.HMMapRenderer;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

public class VectorData {

	private void createCities() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/data25052026/data/cities.csv";
		var pathOut = "/home/senna/SennaWork/Java_course/output_java/cities.gpkg";
		var pathOutshp = "/home/senna/SennaWork/Java_course/output_java/cities_shp.shp";

		var featureBuilder = HMFeatureBuilder.type("cities").geom("the_geom", Point.class, "4326")
				.attr("city", String.class).attr("country", String.class).attr("population", Integer.class);

		var fReader = new fileReader(path);
		List<String> lines = fReader.readLines();

		var gf = new GeometryFactory();
		var FeatureCollection = new DefaultFeatureCollection();
		for (String line : lines) {
			line = line.trim();
			if (!line.startsWith("#") && !line.isEmpty()) {
				String[] split = line.split(",");
				var city = split[0];
				var country = split[1];
				var latitude = Double.parseDouble(split[2]);
				var longitude = Double.parseDouble(split[3]);
				var population = split[4];

				var point = gf.createPoint(new Coordinate(longitude, latitude));
				var feature = featureBuilder.add(point).add(city).add(country).add(population).build();
				FeatureCollection.add(feature);
			}
		}
		String pathWithTable = pathOut + "#cities_from_csv";
		OmsVectorWriter.writeVector(pathWithTable, FeatureCollection);
		OmsVectorWriter.writeVector(pathOutshp, FeatureCollection);

	}

	private void naturalEarth() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/natural_earth_vector.gpkg/packages/natural_earth_vector.gpkg";
		var featureCollection = OmsVectorReader.readVector(path + "#ne_50m_admin_0_countries");
		System.out.println("Number of features: " + featureCollection.size());
//		System.out.println("Number of features: "+featureCollection.getSchema().getCoordinateReferenceSystem());
//		System.out.println("Number of features: "+featureCollection.getBounds());
		try (var featureIterator = featureCollection.features()) {
			while (featureIterator.hasNext()) {
				SimpleFeature feature = featureIterator.next();
				String country = feature.getProperty("NAME").getValue().toString();
				if (country.equals("Italy")) {
					Geometry geometry = (Geometry) feature.getDefaultGeometry();
					System.out.println(geometry.toString().substring(0, 50) + "...");
					var properties = feature.getProperties();
					System.out.println("List of attributes:");

					for (Property property : properties) {
						System.out.println(property.getName() + ": " + property.getValue());
					}
				}
			}
		}
	}

	private void filteredData() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/natural_earth_vector.gpkg/packages/natural_earth_vector.gpkg";
		var filter = HMFilter.fromCql("NAME like 'I%' and POP_EST > 30000000");
		var featureCollection = OmsVectorReader.readVector(path + "#ne_50m_admin_0_countries");
		System.out.println("Feature count: " + featureCollection.size());
		featureCollection = OmsVectorReader.readVector(path + "#ne_50m_admin_0_countries", filter);
		System.out.println("Feature count: " + featureCollection.size());
		try (var featureIterator = featureCollection.features()) {
			while (featureIterator.hasNext()) {
				var feature = featureIterator.next();
				var country = feature.getProperty("NAME").getValue().toString();
				var population = feature.getProperty("POP_EST").getValue().toString();
				System.out.println(country + " " + population);
			}
		}
	}

	private void bbox() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/natural_earth_vector.gpkg/packages/natural_earth_vector.gpkg";
		var gf = new GeometryFactory();
		Point point = gf.createPoint(new Coordinate(11.119983, 46.080428));
		var circle = point.buffer(2);
		var filter = HMFilter.bbox("geom", circle);
		System.out.println("places in the bbox");
		printFilteredData(path, filter);

		filter = HMFilter.intersects("geom", circle);
		System.out.println("Places in circle");
		printFilteredData(path, filter);
	}

	private void printFilteredData(String path, Filter filter) throws Exception {
		var featureCollection = OmsVectorReader.readVector(path + "#ne_50m_populated_places", filter);
		try (var featureIterator = featureCollection.features()) {
			while (featureIterator.hasNext()) {
				var feature = featureIterator.next();
				var name = feature.getProperty("NAME").getValue().toString();
				System.out.println(name);
			}
		}
	}

	private void stylingMaps() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/natural_earth_vector.gpkg/packages/natural_earth_vector.gpkg";
		var ppFilter = HMFilter.fromCql("SOV0NAME='Italy'");
		var populatedPlaceInItaly = OmsVectorReader.readVector(path + "#ne_50m_populated_places", ppFilter);
		var ppLabel = HMStyle.label("NAME").fill("white").halo("red", 2);
//		ReferencedEnvelope bounds = populatedPlaceInItaly.getBounds();
//		bounds.expandBy(1);
		var ppStyle = HMStyle.point().type("square").size(10).color("#FF0000").opacity(0.5).rotation(45)
				.stroke("red", 1).label(ppLabel).build();
		var countryFilter = HMFilter.fromCql("NAME='Italy'");
		var countryLayer = OmsVectorReader.readVector(path + "#ne_50m_admin_0_countries", countryFilter);
		var countryStyle = HMStyle.polygon().fill("green").opacity(0.2).stroke("green", 1).build();

		var italyFeature = DataUtilities.first(countryLayer);
		var italyGeometry = (Geometry) italyFeature.getDefaultGeometry();
		var intersectionFilter = HMFilter.intersects("geom", italyGeometry);

		var riversLayer = OmsVectorReader.readVector(path + "#ne_10m_rivers_lake_centerlines_scale_rank",
				intersectionFilter);
//		var riversStyle = HMStyle.line().stroke("blue", 2).build();
		var riversStyle = HMStyle.line().stroke("blue", 7).where("scalerank <= 6").stroke("blue", 3)
				.where("scalerank >6").build();

		var pathList = new ArrayList<String>();
		for (int i = 0; i < 3; i++) {
			pathList.add("/home/senna/SennaWork/Java_course/output_java/italy_" + i + ".png");
		}

		ReferencedEnvelope bounds = countryLayer.getBounds();
		bounds.expandBy(1);
		var renderer = new HMMapRenderer(3000, 2000);
		renderer.addLayer(countryLayer, countryStyle);
		renderer.render(pathList.get(0));

		renderer.addLayer(riversLayer, riversStyle);
		renderer.render(pathList.get(1));

		renderer.addLayer(populatedPlaceInItaly, ppStyle);
		renderer.render(pathList.get(2));

//		renderer.display();
//		renderer.render("/home/senna/SennaWork/Java_course/output_java/italy.png");

		HMMapRenderer.renderAnimated(pathList, "/home/senna/SennaWork/Java_course/output_java/italy.gif", 1000, true);

	}

	private void countryCentroid() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/natural_earth_vector.gpkg/packages/natural_earth_vector.gpkg";
		var path_out = "/home/senna/SennaWork/Java_course/output_java/countries.gpkg";

		var countryLayer = OmsVectorReader.readVector(path + "#ne_50m_admin_0_countries");
		var featureBuilder = HMFeatureBuilder.type("countries_centroids").geom("the_geo", Point.class, "4326")
				.attr("country", String.class);

		DefaultFeatureCollection outCollection = new DefaultFeatureCollection();

		try (var featureIterator = countryLayer.features()) {
			while (featureIterator.hasNext()) {
				var feature = featureIterator.next();
				var countryGeometry = (Geometry) feature.getDefaultGeometry();
				double maxArea =0;
				Geometry maxGeometry = null;
				for (int i = 0; i < countryGeometry.getNumGeometries(); i++) {
					Geometry GeometryN = countryGeometry.getGeometryN(i);
					double area =GeometryN.getArea();
					if(area>maxArea) {
						maxArea = area;
						maxGeometry= GeometryN;
					}
				}
				
				Point centroid = maxGeometry.getCentroid();
				var counttryName = feature.getProperty("NAME").getValue().toString();
				var centroidFeature = featureBuilder.add(centroid).add(counttryName).build();
				outCollection.add(centroidFeature);
			}
		}
		OmsVectorWriter.writeVector(path_out+"#countries_centroids", outCollection);

	}

	public static void main(String[] args) throws Exception {
		var v = new VectorData();
//		v.createCities();
//		v.naturalEarth();
//		v.filteredData();
//		v.bbox();
//		v.stylingMaps();
		v.countryCentroid();
	}

}
