package org.geoframe.coursetests;

import java.util.ArrayList;
import java.util.List;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.hortonmachine.HM;
import org.hortonmachine.gears.utils.crs.HMCrsRegistry;
import org.hortonmachine.gears.utils.crs.HMCrsTransformer;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.operation.buffer.BufferParameters;

public class Geospatial {

	private Polygon g1;
	private Polygon g2;
	private Point g3;
	private Point g4;
	private LineString g5;
	private Polygon g6;
	private GeometryFactory gf;
	private GeometryCollection gc;

	public Geospatial() {
		gf = new GeometryFactory();

		var coords_1 = new Coordinate[5];
		coords_1[0] = new Coordinate(0, 0);
		coords_1[1] = new Coordinate(5, 0);
		coords_1[2] = new Coordinate(5, 5);
		coords_1[3] = new Coordinate(0, 5);
		coords_1[4] = new Coordinate(0, 0);

		g1 = gf.createPolygon(coords_1);

		var coords_2 = new Coordinate[5];
		coords_2[0] = new Coordinate(5, 0);
		coords_2[1] = new Coordinate(5, 2);
		coords_2[2] = new Coordinate(7, 2);
		coords_2[3] = new Coordinate(7, 0);
		coords_2[4] = new Coordinate(5, 0);

		g2 = gf.createPolygon(coords_2);

//		var coords_3= new Coordinate[1];
//		coords_3[0]= new Coordinate(4, 1);

		g3 = gf.createPoint(new Coordinate(4, 1));
		g4 = gf.createPoint(new Coordinate(5, 4));
		g5 = gf.createLineString(new Coordinate[] { new Coordinate(1, 0), new Coordinate(1, 6) });
		var coords_6 = new Coordinate[5];
		coords_6[0] = new Coordinate(3, 3);
		coords_6[1] = new Coordinate(3, 6);
		coords_6[2] = new Coordinate(6, 6);
		coords_6[3] = new Coordinate(6, 3);
		coords_6[4] = new Coordinate(3, 3);
		g6 = gf.createPolygon(coords_6);

//		HM.plotJtsGeometries(List.of(g1,g2,g3,g4,g5,g6));

	}

	private void lengthAreaDistance() {
		System.out.println("g1 perimeter: " + g1.getLength());
		System.out.println("g1 area: " + g1.getArea());

		System.out.println("g5 length: " + g5.getLength());
		System.out.println("g5 area: " + g5.getArea());

		System.out.println("g3 perimeter: " + g3.getLength());
		System.out.println("g3 area: " + g3.getArea());

		System.out.println("The distance between g4 and g5 is:" + g5.distance(g4));
	}

	private void predicates() {
//		System.out.println(g1.intersects(g4));
//		System.out.println(g1.touches(g2));
//		System.out.println(g1.contains(g5));
		System.out.println(g1.covers(g4));
	}

	private void functions() {
		var g1_g6 = g1.intersection(g6);
//		System.out.println(g1_g6);
//		HM.plotJtsGeometries(List.of(g1,g6,g1_g6));
		var g1_g2 = g1.intersection(g2);
		System.out.println(g1_g2);

//		HM.plotJtsGeometries(List.of(g1,g2,g1_g2));

		var g1_g5 = g1.intersection(g5);
//		System.out.println(g1_g5);
//		HM.plotJtsGeometries(List.of(g1,g5,g1_g5));

		var g1_g6_sym = g1.symDifference(g6);
//		System.out.println(g1_g6_sym);
//		HM.plotJtsGeometries(List.of(g1_g6_sym));

		var g1_g6_union = g1.union(g6);
//		System.out.println(g1_g6_union);
//		HM.plotJtsGeometries(List.of(g1_g6_union));

		var g1_g5_union = g1.union(g5);
//		System.out.println(g1_g5_union);
//		HM.plotJtsGeometries(List.of(g1_g5_union));

		var g1_g6_diff = g1.difference(g6);
//		System.out.println(g1_g6_diff);
//		HM.plotJtsGeometries(List.of(g1_g6_diff));

		var g6_g1_diff = g1.difference(g6);
//		System.out.println(g6_g1_diff);
//		HM.plotJtsGeometries(List.of(g6_g1_diff));

		var b1 = g3.buffer(1.0);
		var b2 = g3.buffer(1.0, 2);
		var b3 = g5.buffer(1.0, 8, BufferParameters.CAP_ROUND);
		var b4 = g5.buffer(1.0, 8, BufferParameters.CAP_FLAT);
		var b5 = g5.buffer(1.0, 8, BufferParameters.CAP_SQUARE);

//		HM.plotJtsGeometries(List.of(g5,b3,b4,b5));
//		HM.plotJtsGeometries(List.of(g3,b1,b2));

		GeometryCollection gc = gf.createGeometryCollection(new Geometry[] { g1, g2, g3, g4, g5, g6 });

		Geometry convexHull = gc.convexHull();
		HM.plotJtsGeometries(List.of(convexHull));

	}

	private void projections() throws Exception {
		CoordinateReferenceSystem crs4326 = HMCrsRegistry.INSTANCE.getCrs("EPSG:4326");
		CoordinateReferenceSystem crs32632 = HMCrsRegistry.INSTANCE.getCrs("EPSG:32632");
		Point gardaLake4326 = gf.createPoint(new Coordinate(10.633967, 45.954776));

		HMCrsTransformer transformer = new HMCrsTransformer(crs4326, crs32632);
		Geometry gardaLake32632 = transformer.transform(gardaLake4326);

		System.out.println("The lake in 4326: " + gardaLake4326);
		System.out.println("The lake in 32632: " + gardaLake32632);

	}

	private void utmGrid() {
		var extent = 6;
		var gf = new GeometryFactory();
		var polygons = new ArrayList<Geometry>();
		for (double lon = -180; lon < 180; lon = lon + extent) {
			// create polygon
			Polygon polygon = gf.createPolygon(
					new Coordinate[] {
							new Coordinate(lon, 85),
							new Coordinate(lon + extent, 85),
							new Coordinate(lon + extent, -85),
							new Coordinate(lon, -85),
							new Coordinate(lon, 85) });

			// add polygon to list
			polygons.add(polygon);
		}
		
		System.out.println(polygons);
		
		HM.plotJtsGeometries(polygons);

	}



	public static void main(String[] args) throws Exception {

		var g = new Geospatial();
//		g.lengthAreaDistance();
//		g.predicates();
//		g.functions();
//		g.projections();
		g.utmGrid();
	}

}
