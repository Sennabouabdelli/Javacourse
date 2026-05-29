package org.geoframe.coursetests;

import java.awt.Point;
import java.lang.module.ModuleDescriptor.Builder;

import org.geotools.api.style.Style;
import org.geotools.feature.DefaultFeatureCollection;
import org.hortonmachine.HM;
import org.hortonmachine.gears.io.vectorwriter.OmsVectorWriter;
import org.hortonmachine.gears.libs.modules.GridNodeNG;
import org.hortonmachine.gears.libs.modules.HMRaster;
import org.hortonmachine.gears.utils.RegionMap;
import org.hortonmachine.gears.utils.crs.HMCrsRegistry;
import org.hortonmachine.gears.utils.features.HMFeatureBuilder;
import org.hortonmachine.gui.utils.HMMapRenderer;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;

public class RasterData {

	private void getRasterFormats() {
		var formats = HM.getRegisteredRasterFormats();
		System.out.println(formats);

	}

	private void rasterInformation() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/data25052026/data/dtm_flanginec.asc";
		try (var raster = HMRaster.fromFile(path)) {
			RegionMap regionMap = raster.getRegionMap();
			Integer srid = HMCrsRegistry.getSrid(raster.getCrs());
			System.out.println("Proj code: " + srid);
			System.out.println("Bounds: " + regionMap.toEnvelope());
			System.out.println("Cols x Rows :" + regionMap.getCols() + " x " + regionMap.getRows());
			System.out.println("Resolution: " + regionMap.getXres() + " x " + regionMap.getYres());
			System.out.println("Novalue: " + raster.getNovalue());
			System.out.println("Is -9999 a non value: " + raster.isNovalue(-9999.0));
			double[] minMax = raster.getMinMax();
			System.out.println("min/max= " + minMax[0] + "/" + minMax[1]);

			Coordinate coordinate = raster.getWorld(10, 10);
			System.out.println("World coordinate of col 10 and row 10: " + coordinate);
			Point cell = raster.getCell(coordinate);
			System.out.println("Cell point of world coordinate: " + coordinate + " is " + cell);

			GridNodeNG gridNode = raster.getGridNodeNG(10, 10);
			System.out.println(gridNode);

//			System.out.println(regionMap);
//			raster.close();
		}

	}

	private void rasterSummary() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/data25052026/data/dtm_flanginec.asc";
		try (var raster = HMRaster.fromFile(path)) {
			double myMin = Double.POSITIVE_INFINITY;
			double myMax = Double.NEGATIVE_INFINITY;
			int novalue = 0;
			double sum = 0;
			double activeCellCount = 0;
			for (int row = 0; row < raster.getRows(); row++) {
				for (int col = 0; col < raster.getCols(); col++) {
					double value = raster.getValue(col, row);
					if (raster.isNovalue(value)) {
						continue;
					}
					myMin = Math.min(myMin, value);
					myMax = Math.max(myMax, value);
					sum = sum + value;
					activeCellCount++;
				}
			}
			double novalueCount = raster.getCols() * raster.getRows() - activeCellCount;
			double[] minMax = raster.getMinMax();
			double myMean = sum / (raster.getRows() * raster.getCols());
			System.out.println("minimum elevation:" + myMin);
			System.out.println("maximum elevation:" + myMax);
			System.out.println("mean elevation:" + myMean);
			System.out.println("raster min: " + minMax[0] + " raster max: " + minMax[1]);
			System.out.println("Value counts: " + activeCellCount);
			System.out.println("No value counts: " + novalueCount);
		}

	}

	private void styleRasters() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/data25052026/data/dtm_flanginec.asc";
		var pathaspect = "/home/senna/SennaWork/Java_course/data25052026/data/aspect_flanginec.asc";
		var outputPath = "/home/senna/SennaWork/Java_course/output_java/elevation_cut.tif";
		try (var raster = HMRaster.fromFile(path)) {
			var aspect = HMRaster.fromFile(pathaspect);
//			System.out.println(HM.printColorTables());
			var outRaster = new HMRaster.HMRasterWritableBuilder().setTemplate(raster).setCopyValues(false).build();
			for (int row = 0; row < outRaster.getRows(); row++) {
				for (int col = 0; col < outRaster.getCols(); col++) {
					var value = raster.getValue(col, row);
					if (!raster.isNovalue(value)) {
						if (value < 1400 || value > 1600) {
							outRaster.setValue(col, row, value);

						}
					}
				}
			}
			outRaster.writeToFile(outputPath);
			double[] minMax = raster.getMinMax();
			Style rasterStyle = HM.styleForColorTableGT("elev", minMax[0], minMax[1], 1.0);
			minMax = aspect.getMinMax();
			Style aspectStyle = HM.styleForColorTableGT("aspect", minMax[0], minMax[1], 0.6);
			minMax = outRaster.getMinMax();
			Style outRasterStyle = HM.styleForColorTableGT("rainbow", minMax[0], minMax[1], 1.0);
			var renderer = new HMMapRenderer(800, 600);
//			renderer.addLayer(raster, rasterStyle);
			renderer.addLayer(aspect, aspectStyle);
			renderer.addLayer(outRaster, outRasterStyle);
			renderer.display();
		}
	}

	private void rasterExtrema() throws Exception {
		var path = "/home/senna/SennaWork/Java_course/data25052026/data/dtm_flanginec.asc";
		var path_out= "/home/senna/SennaWork/Java_course/output_java/coordinates_minmax.gpkg";
		try (var raster = HMRaster.fromFile(path)) {
			double minValue = Double.POSITIVE_INFINITY;
			double maxValue = Double.NEGATIVE_INFINITY;
			Coordinate minCoord = null;
			Coordinate maxCoord = null;
			for (int row = 0; row < raster.getRows(); row++) {
				for (int col = 0; col < raster.getCols(); col++) {
					double value = raster.getValue(col, row);
					if (!raster.isNovalue(value)) {
						if (value < minValue) {
							minValue = value;
							minCoord = raster.getWorld(col, row);
							minCoord.z = minValue;
						}
						if (value > maxValue) {
							maxValue = value;
							maxCoord = raster.getWorld(col, row);
							maxCoord.z = maxValue;
						}
					}

				}
			}
			System.out.println(minCoord);
			System.out.println(maxCoord);
			var builder = HMFeatureBuilder.type("extremes")
					.geom("geom", org.locationtech.jts.geom.Point.class, "EPSG:3003")
					.attr("elev", Double.class)
					.attr("col", Integer.class)
					.attr("row", Integer.class);

			var gf = new GeometryFactory();
			
			Point minCell = raster.getCell(minCoord);
			
			var minFeature= builder.add(gf.createPoint(minCoord))
			.add(minValue)
			.add(minCell.x)
			.add(minCell.y)
			.build();
			
			Point maxCell = raster.getCell(maxCoord);
			var maxFeature= builder.add(gf.createPoint(maxCoord))
			.add(maxValue)
			.add(maxCell.x)
			.add(maxCell.y)
			.build();

			DefaultFeatureCollection outFc = new DefaultFeatureCollection();
			outFc.add(minFeature);
			outFc.add(maxFeature);
			
			OmsVectorWriter.writeVector(path_out + "#minmax_oords", outFc);

		}
	}

	public static void main(String[] args) throws Exception {
		var r = new RasterData();
//		r.getRasterFormats();
//		r.rasterInformation();
//		r.rasterSummary();
//		r.styleRasters();
		r.rasterExtrema();

	}

}
