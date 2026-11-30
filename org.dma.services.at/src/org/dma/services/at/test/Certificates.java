/*******************************************************************************
 * Copyright 2008-2025 Marco Lopes (marcolopespt@gmail.com)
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
package org.dma.services.at.test;

import org.dma.java.security.JKSCertificate;
import org.dma.java.security.JKSCertificate.KEYSTORE_TYPES;

public class Certificates {

	@Deprecated
	JKSCertificate saPubKey = new JKSCertificate(KEYSTORE_TYPES.JKS, "certificates/saPubKey.jks", "saKeyPubPass", "sapubkey.prod");

	@Deprecated
	/** Trusted Store Certificate */
	public static final JKSCertificate TrustStoreAT = new JKSCertificate(KEYSTORE_TYPES.JKS, "certificates/output/TrustStoreAT.jks", "123456", "portaldasfinancas");

	/** Tax Authority Public KEY */
	public static final JKSCertificate ChavePublicaAT = new JKSCertificate(KEYSTORE_TYPES.JKS, "certificates/output/ChavePublicaAT.jks", "123456", "sapubkey");

	/** Webservices TEST Certificate */
	public static final JKSCertificate TesteWebservices = new JKSCertificate(KEYSTORE_TYPES.PKCS12, "certificates/output/TesteWebservices.pfx", "TESTEwebservice");


}
