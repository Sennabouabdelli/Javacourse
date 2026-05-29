package org.geoframe.coursetests;

import java.util.List;

import org.hortonmachine.HM;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.operation.distance.DistanceOp;

public class CenroidTests {
	
	public static void main(String[] arg) {
		var gf = new GeometryFactory();
		Polygon polygon = gf.createPolygon(new Coordinate[] {
				new Coordinate(100, 300),
				new Coordinate(300, 300),
				new Coordinate(300, 0),
				new Coordinate(100, 0),
				new Coordinate(100, 100),
				new Coordinate(250, 100),
				new Coordinate(250, 200),
				new Coordinate(100, 200),
				new Coordinate(100, 300),
		});
		var centroid= polygon.getCentroid();
		Point interiorpoint = polygon.getInteriorPoint();
		var shrinkedBuffer=polygon.buffer(-5);
//		var nearestPoints= DistanceOp.nearestPoints(centroid, polygon);
		var nearestPoints= DistanceOp.nearestPoints(centroid, shrinkedBuffer);
		var nearestPointOnThePolygon=gf.createPoint(nearestPoints[1]);
		
		HM.plotJtsGeometries(List.of(polygon,centroid,interiorpoint,nearestPointOnThePolygon,shrinkedBuffer));
		
	}
	
	
	
	
	
	
}
