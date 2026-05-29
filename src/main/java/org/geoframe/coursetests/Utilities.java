package org.geoframe.coursetests;import org.geotools.filter.function.FilterFunction_strStartsWith;

public class Utilities {

	public static double degreedToDecimal(String degMinSec) {
//		dec = degrees+minutes/60+ seconds/3600
		String[] myString = degMinSec.split(":");
		double Deg = Double.parseDouble(myString[0]);
		double Min = Double.parseDouble(myString[1]);
		double Sec = Double.parseDouble(myString[2]);
		
		double Min_to_Deg = Min/60;
		double Sec_to_Deg = Sec/3600;
		double sum= Math.abs(Deg)+Min_to_Deg+Sec_to_Deg;
//		double sign_deg=Math.signum(Deg);

		if(degMinSec.startsWith("-")) {
			sum= sum*-1;
		}
			
		
		return sum;   //*sign_deg;
	}
	

	public static void main(String[] args) {
		System.out.println(Utilities.degreedToDecimal("-14:32:00"));
	}

}
