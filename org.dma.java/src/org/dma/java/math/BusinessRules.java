/*******************************************************************************
 * Copyright 2008-2026 Marco Lopes (marcolopespt@gmail.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Contributors
 * Marco Lopes (marcolopespt@gmail.com)
 *******************************************************************************/
package org.dma.java.math;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;


public class BusinessRules {

	public static final BigDecimal DECIMAL_100 = BigDecimal.valueOf(100);


	private static BigDecimal normalize(BigDecimal value) {

		return value.scale()<0 ? value.setScale(0) : value;

	}


	/**
	 * Proportional value<br>
	 * Rule of three: a -> b; c -> x<br>
	 * Formula: b * c / a<br>
	 * Example: 100 -> 25, 200 -> 50
	 */
	public static BigDecimal proportionalValue(BigDecimal a, BigDecimal b, BigDecimal c) {

		return a.signum()==0 ? BigDecimal.ZERO :
			normalize(b.multiply(c).divide(a, MathContext.DECIMAL64));

	}


	/**
	 * Average price (weighted)<br>
	 * Formula: (stock * price1 + entries * price2) / (stock + entries)<br>
	 * Example: 100, 10, 100, 20 = 15
	 */
	public static BigDecimal averagePrice(BigDecimal stock, BigDecimal price1, BigDecimal entries, BigDecimal price2) {

		return normalize(entries.signum()<=0 ? price1 :
			stock.signum()<=0 ? price2 :
				(stock.multiply(price1).add(entries.multiply(price2))).
				divide(stock.add(entries), MathContext.DECIMAL64));

	}


	/**
	 * Sale price<br>
	 * Formula: cost / (1 - (margin / 100))<br>
	 * Example: 200, 20% = 250
	 */
	public static BigDecimal salePrice(BigDecimal cost, BigDecimal margin) {

		return normalize(cost.divide(BigDecimal.ONE.subtract(margin.divide(DECIMAL_100)), MathContext.DECIMAL64));

	}


	/**
	 * Markup percentage<br>
	 * Formula: (price - cost) / cost * 100<br>
	 * Example: 200, 20 = 900%
	 */
	public static BigDecimal markupPercentage(BigDecimal price, BigDecimal cost) {

		return cost.signum()==0 ? BigDecimal.ZERO :
			normalize((price.subtract(cost)).divide(cost, MathContext.DECIMAL64).multiply(DECIMAL_100));

	}


	/**
	 * Added percentages<br>
	 * Formula: perc1 + (100 - perc1) * (perc2 / 100)<br>
	 * Example: 60% + 50% = 80%
	 */
	public static BigDecimal addedPercentages(BigDecimal perc1, BigDecimal perc2) {

		return normalize(perc1.add((DECIMAL_100.subtract(perc1)).multiply(perc2.divide(DECIMAL_100))));

	}


	/**
	 * Added percentages<br>
	 * Formula: perc1 + (100 - perc1) * (perc2 / 100) + ...<br>
	 * Example: 60% + 50% + 40% = 88%
	 */
	public static BigDecimal addedPercentages(BigDecimal...perc) {

		BigDecimal result=BigDecimal.ZERO;

		BigDecimal total=DECIMAL_100;
		for(int i=0; i<perc.length; i++){
			BigDecimal value=percentageValue(total, perc[i]);
			result=result.add(value);
			total=total.subtract(value);
		}

		return normalize(result);

	}


	/**
	 * Value percentage<br>
	 * Formula: value * 100 / total<br>
	 * Example: 200, 20 = 10%
	 */
	public static BigDecimal valuePercentage(BigDecimal total, BigDecimal value) {

		return total.signum()==0 ? BigDecimal.ZERO :
			normalize(value.multiply(DECIMAL_100).divide(total, MathContext.DECIMAL64));

	}


	/**
	 * Percentage value<br>
	 * Formula: total * perc / 100<br>
	 * Example: 200, 20% = 40
	 */
	public static BigDecimal percentageValue(BigDecimal total, BigDecimal perc) {

		return normalize(total.multiply(perc).divide(DECIMAL_100));

	}


	/**
	 * Value with included percentage<br>
	 * Formula: value / (1 - (perc / 100))<br>
	 * Example: 200, 20% = 250
	 */
	public static BigDecimal valueIncluded(BigDecimal value, BigDecimal perc) {

		return perc.compareTo(DECIMAL_100)==0 ? BigDecimal.ZERO :
			normalize(value.divide(BigDecimal.ONE.subtract(perc.divide(DECIMAL_100)), MathContext.DECIMAL64));

	}


	/**
	 * Value without included percentage<br>
	 * Formula: value / (1 + (perc / 100))<br>
	 * Example: 240, 20% = 200
	 */
	public static BigDecimal valueExcluded(BigDecimal value, BigDecimal perc) {

		return normalize(value.divide(BigDecimal.ONE.add(perc.divide(DECIMAL_100)), MathContext.DECIMAL64));

	}


	/**
	 * Value added by the percentage<br>
	 * Formula: value + (value * perc / 100)<br>
	 * Example: 200, 20% = 240
	 */
	public static BigDecimal valueAdded(BigDecimal value, BigDecimal perc) {

		return normalize(value.add(percentageValue(value, perc)));

	}


	/**
	 * Value reduced by the percentage<br>
	 * Formula: value - (value * perc / 100)<br>
	 * Example: 200, 20% = 160
	 */
	public static BigDecimal netValue(BigDecimal value, BigDecimal perc) {

		return normalize(value.subtract(percentageValue(value, perc)));

	}


	/**
	 * Rounds the number to the nearest multiple<br>
	 * Numbers can be with or without decimals<br>
	 */
	public static BigDecimal round(BigDecimal value, BigDecimal rounding, RoundingMode roundingMode) {

		return rounding.signum()==0 ? normalize(value) :
			normalize((value.divide(rounding,0,roundingMode)).multiply(rounding));

	}


	/**
	 * Rounds the number to the nearest multiple<br>
	 * Numbers can be with or without decimals<br>
	 * Example: 5, 10 = 10
	 * <p>
	 * HALF_UP<br>
	 * Rounding mode to round towards "nearest neighbor" unless
	 * both neighbors are equidistant, in which case round up.
	 * Behaves as for RoundingMode.UP if the discarded fraction is >= 0.5;
	 * otherwise, behaves as for RoundingMode.DOWN.
	 * Note that this is the rounding mode commonly taught at school.
	 */
	public static BigDecimal roundUp(BigDecimal value, BigDecimal rounding) {

		return round(value, rounding, RoundingMode.HALF_UP);

	}


	/**
	 * Rounds the number to the nearest multiple<br>
	 * Numbers can be with or without decimals<br>
	 * Example: 5, 10 = 0
	 * <p>
	 * HALF_DOWN<br>
	 * Rounding mode to round towards "nearest neighbor" unless
	 * both neighbors are equidistant, in which case round down.
	 * Behaves as for RoundingMode.UP if the discarded fraction is > 0.5;
	 * otherwise, behaves as for RoundingMode.DOWN.
	 */
	public static BigDecimal roundDown(BigDecimal value, BigDecimal rounding) {

		return round(value, rounding, RoundingMode.HALF_DOWN);

	}


	public static void main(String[] args) {

		System.out.println("JAVA BigDecimal test");
		BigDecimal value1=new BigDecimal("100.005");
		BigDecimal value2=new BigDecimal("10.01");
		System.out.println(value1);
		System.out.println(value2);
		System.out.println(value1.setScale(2, RoundingMode.HALF_UP));
		System.out.println(value1.setScale(2, RoundingMode.HALF_DOWN));
		System.out.println(value1.divide(value2, 0, RoundingMode.HALF_UP).multiply(value2));
		System.out.println(value1.divide(value2, 0, RoundingMode.HALF_DOWN).multiply(value2));
		System.out.println(value1.divide(value2, MathContext.DECIMAL32).multiply(value2));
		System.out.println(value1.divide(value2, MathContext.DECIMAL64).multiply(value2));
		System.out.println(value1.divide(value2, MathContext.DECIMAL128).multiply(value2));

		System.out.println("Proportional Value (50): "+proportionalValue(new BigDecimal("100"), new BigDecimal("25"), new BigDecimal("200")));
		System.out.println("Average Price (15): "+averagePrice(new BigDecimal("100"), new BigDecimal("10"), new BigDecimal("100"), new BigDecimal("20")));
		System.out.println("Sale Price (250): "+salePrice(new BigDecimal("200"), new BigDecimal("20")));
		System.out.println("Markup Percentage (900%): "+markupPercentage(new BigDecimal("200"), new BigDecimal("20")));
		System.out.println("Added Percentages (80%): "+addedPercentages(new BigDecimal("60"), new BigDecimal("50")));
		System.out.println("Added Percentages (88%): "+addedPercentages(new BigDecimal("60"), new BigDecimal(50), new BigDecimal("40")));
		System.out.println("Value Percentage (10%): "+valuePercentage(new BigDecimal("200"), new BigDecimal("20")));
		System.out.println("Percentage Value (40): "+percentageValue(new BigDecimal("200"), new BigDecimal("20")));
		System.out.println("Value Included (250): "+valueIncluded(new BigDecimal("200"), new BigDecimal("20")));
		System.out.println("Value Excluded (200): "+valueExcluded(new BigDecimal("240"), new BigDecimal("20")));
		System.out.println("Value Added (240): "+valueAdded(new BigDecimal("200"), new BigDecimal("20")));
		System.out.println("Net Value (160): "+netValue(new BigDecimal("200"), new BigDecimal("20")));
		System.out.println("round Up (10): "+roundUp(new BigDecimal("5.0"), new BigDecimal("10.0")));
		System.out.println("round Down (0): "+roundDown(new BigDecimal("5.0"), new BigDecimal("10.0")));

		System.out.println("DIVISION by ZERO test");
		proportionalValue(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
		averagePrice(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
		salePrice(BigDecimal.ZERO, BigDecimal.ZERO);
		markupPercentage(BigDecimal.ZERO, BigDecimal.ZERO);
		addedPercentages(BigDecimal.ZERO, BigDecimal.ZERO);
		addedPercentages(BigDecimal.ZERO);
		valuePercentage(BigDecimal.ZERO, BigDecimal.ZERO);
		percentageValue(BigDecimal.ZERO, BigDecimal.ZERO);
		valueIncluded(BigDecimal.ZERO, new BigDecimal(100));
		valueExcluded(BigDecimal.ZERO, BigDecimal.ZERO);
		valueAdded(BigDecimal.ZERO, BigDecimal.ZERO);
		netValue(BigDecimal.ZERO, BigDecimal.ZERO);
		roundUp(BigDecimal.ZERO, BigDecimal.ZERO);
		roundDown(BigDecimal.ZERO, BigDecimal.ZERO);

	}

}