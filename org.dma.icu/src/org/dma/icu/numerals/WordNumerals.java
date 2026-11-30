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
package org.dma.icu.numerals;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Locale;

import com.ibm.icu.text.RuleBasedNumberFormat;

public class WordNumerals implements IWordNumerals {

	private final RuleBasedNumberFormat format;

	//number of decimals
	private final int scale;
	//unit label
	private final NumeralUnit unit;

	public WordNumerals(Locale locale, int scale, NumeralUnit unit) {
		this.format=new RuleBasedNumberFormat(locale, RuleBasedNumberFormat.SPELLOUT);
		this.scale=scale;
		this.unit=unit;
	}


	private String capitalize(String string) {
		return string.substring(0,1).toUpperCase() + string.substring(1);
	}

	private String format(BigInteger value, String unit) {
		return format.format(value).concat(" ").concat(unit);
	}

	@Override
	public String toString(BigDecimal value) {

		BigDecimal scaled=value.abs().setScale(scale, RoundingMode.HALF_UP);
		BigInteger integer=scaled.abs().toBigInteger();
		BigInteger decimal=(scaled.subtract(new BigDecimal(integer))).multiply(new BigDecimal(100)).toBigInteger();

		if (scaled.signum()==0) return capitalize(format(BigInteger.ZERO, unit.main));

		StringBuilder sb=new StringBuilder();
		if (integer.signum()>0) sb.append(format(integer, unit.main));
		if (decimal.signum()>0){
			if (sb.length()>0) sb.append(' ');
			sb.append(format(decimal, unit.fractional));
		}return capitalize(sb.toString());

	}


	public static void main(String[] args) {

		WordNumerals numerals=new PTWordNumerals(2);

		//OVERFLOW
		System.out.println("=== OVERFLOW ===");
		for(BigDecimal value: new BigDecimal[]{
			new BigDecimal("999999999999999999.99"),
			new BigDecimal("1000000000000000000")}){
			System.out.println(String.format("%-14s", value.toPlainString())+": "+numerals.toString(value));
		}

		//INTERVAL
		int index=0;
		for(double[] interval: new double[][]{
			{0.0, 0.09, 0.01},
			{0.90, 0.99, 0.01},
			{1, 1.99, 0.01},
			{2, 2.99, 0.1},
			{3, 200, 1},
			{999, 1_001, 1},
			{1_229, 1_231, 1},
			{1_999, 2_001, 1},
			{9_999, 10_001, 1},
			{101_099, 101_101, 1},
			{123_449, 123_451, 1},
			{999_999, 1_000_001, 1},
			{10_010_099, 10_010_101, 1},
			{12_345_669, 12_345_671, 1},
			{999_999_999, 1_000_000_001, 1},
			{1_000_567_099, 1_000_567_101, 1},
			{1_000_010_000, 1_000_010_002, 1},
			{1_001_000_000, 1_001_000_002, 1},
			{1_010_010_000, 1_010_010_002, 1},
			{1_234_567_889, 1_234_567_891, 1}}){
			System.out.println();
			System.out.println("=== INTERVAL #"+(index++)+" ===");
			for(BigDecimal value=BigDecimal.valueOf(interval[0]); value.doubleValue()<=interval[1]; value=value.add(BigDecimal.valueOf(interval[2]))){
				System.out.println(String.format("%-14s", value.toPlainString())+": "+numerals.toString(value));
			}
		}

		//GRAMMAR
		System.out.println();
		System.out.println("=== Nova Gramatica do Portugues Contemporaneo ===");
		for(BigDecimal value: new BigDecimal[]{
			new BigDecimal("999"),
			new BigDecimal("1230"),
			new BigDecimal("1200"),
			new BigDecimal("293572"),
			new BigDecimal("332415741211")}){
			System.out.println(String.format("%-14s", value.toPlainString())+": "+numerals.toString(value));
		}

	}


}