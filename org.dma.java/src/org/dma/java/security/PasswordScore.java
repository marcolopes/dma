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
package org.dma.java.security;

import com.nulabinc.zxcvbn.Strength;
import com.nulabinc.zxcvbn.Zxcvbn;

import org.dma.java.util.MessageLine;

public class PasswordScore {

	public enum SCORE_LEVEL {

		WEAK ("Weak"),
		FAIR ("Fair"),
		GOOD ("Good"),
		STRONG ("Strong"),
		VERY_STRONG ("Very strong"),
		UNKNOWN ("Unknown");

		public final String description;

		private SCORE_LEVEL(String description) {
			this.description=description;
		}

		public static SCORE_LEVEL get(Strength strength) {
			try{return values()[strength.getScore()];}
			catch(Exception e){}
			return UNKNOWN;
		}

	}

	private final SCORE_LEVEL score;
	private final String warning;

	public SCORE_LEVEL getScore() {return score;}
	public String getWarning() {return warning;}

	public PasswordScore(String password) {
		Strength strength=new Zxcvbn().measure(password);
		this.score=SCORE_LEVEL.get(strength);
		this.warning=strength.getFeedback().getWarning();
	}

	@Override
	public String toString() {
		MessageLine line=new MessageLine(score.description);
		if (!warning.isEmpty()) line.parentheses(warning);
		return line.toString();
	}

}