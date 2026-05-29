package org.geoframe.coursetests.modules;

import java.util.ArrayList;
import java.util.List;

import org.geotools.api.style.Style;
import org.hortonmachine.HM;
import org.hortonmachine.gears.libs.modules.HMConstants;
import org.hortonmachine.gears.libs.modules.HMModel;
import org.hortonmachine.gears.libs.modules.HMRaster;
import org.hortonmachine.gears.modules.r.interpolation2d.core.IDWInterpolator;
import org.hortonmachine.gears.utils.style.HMStyle;
import org.hortonmachine.gui.utils.HMMapRenderer;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Point;

import oms3.annotations.Author;
import oms3.annotations.Description;
import oms3.annotations.Documentation;
import oms3.annotations.Execute;
import oms3.annotations.In;
import oms3.annotations.Keywords;
import oms3.annotations.Label;
import oms3.annotations.License;
import oms3.annotations.Name;
import oms3.annotations.UI;
import oms3.annotations.Unit;

@Description("A rain interpolation module.")
@Documentation("")
@Author(name = "Senna Bouabdelli", contact = "senna.bouabdelli@unitn.it")
@Keywords("rain, interpolation, idw")
@Label("javacoursetest")
@Name("rainInterpolator")
@License("GPL3")

public class RainInterpolationModel extends HMModel {
	@Description("the elevation model to use")
	@UI(HMConstants.FILEIN_UI_HINT_RASTER)
	@Unit
	@In
	public String inElevationModel;

	@Description("the rainfall data")
	@UI(HMConstants.FILEIN_UI_HINT_VECTOR)
	@Unit("mm")
	@In
	public String inRainfallData;

	@Description("the elevation model to use")
	@UI(HMConstants.FILEOUT_UI_HINT)
	@Unit
	@In
	public String outRainfallRaster;

	@Execute
	public void process() throws Exception {
		var raster = getHMRaster(inElevationModel);
		var rainfallFC = getVector(inRainfallData);
		List<Coordinate> coordinates3D = new ArrayList<Coordinate>();
		try (var rainfallIterator = rainfallFC.features()) {
			while (rainfallIterator.hasNext()) {
				var feature = rainfallIterator.next();
				Point point = (Point) feature.getDefaultGeometry();
				double rainfallValue = (double) feature.getAttribute("mm");
				var rainfallCoordinate = new Coordinate(point.getX(), point.getY(), rainfallValue);
				System.out.println(rainfallCoordinate);
				coordinates3D.add(rainfallCoordinate);
			}
		}
		var outRaster = new HMRaster.HMRasterWritableBuilder().setTemplate(raster).setCopyValues(false).build();
		var idwInterpolator = new IDWInterpolator();
//				idwInterpolator.getValue(null, rainfallCoordinate)

		for (int row = 0; row < raster.getRows(); row++) {
			for (int col = 0; col < raster.getCols(); col++) {
				Coordinate interpolatedCoordinate = raster.getWorld(col, row);
				var value = idwInterpolator.getValue(coordinates3D, interpolatedCoordinate);
				outRaster.setValue(col, row, value);

			}
		}
		outRaster.writeToFile(outRainfallRaster);
		var mapRenderer =new HMMapRenderer();
		var minmax=outRaster.getMinMax();
		Style outStyle = HM.styleForColorTableGT("rainbow", minmax[0], minmax[1], 1.0);
		var label=HMStyle.label("mm").fill("black").halo("white",2).displacement(0, 15)
				.font(HMStyle.font().italic().size(30));
		HMStyle rainStyle = HMStyle.point().color("blue").stroke("blue",1).size(15).label(label);
		mapRenderer.addLayer(outRaster, outStyle);
		mapRenderer.addLayer(rainfallFC, rainStyle);

		mapRenderer.display();
	}

	public static void main(String[] args) throws Exception {
		var rainInterp = new RainInterpolationModel();
		rainInterp.inElevationModel = "/home/senna/SennaWork/Java_course/data25052026/data/dtm_flanginec.asc";
		rainInterp.inRainfallData = "/home/senna/SennaWork/Java_course/data25052026/data/rainfall.gpkg";
		rainInterp.outRainfallRaster = "/home/senna/SennaWork/Java_course/output_java/rainfall.tif";
		rainInterp.process();

	}

}
