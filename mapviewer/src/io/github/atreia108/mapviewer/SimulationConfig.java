/*-
 * SPDX-License-Identifier: BSD-3-Clause
 * Copyright (c) 2025 Hridyanshu Aatreya <Hridyanshu.Aatreya2@brunel.ac.uk>
 * All rights reserved.

 * Redistribution and use in source and binary forms, with or without 
 * modification, are permitted provided that the following conditions 
 * are met:
 * 1. Redistributions of source code must retain the above copyright notice, 
 *	  this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the 
 *    documentation and/or other materials provided with the distribution.
 * 3. Neither the name of the copyright holder nor the names of its 
 * 	  contributors may be used to endorse or promote products derived from this
 *    software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE AUTHOR AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE AUTHOR OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 * 
 */

package io.github.atreia108.mapviewer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class SimulationConfig
{
	private static final String LOCAL_SETTINGS_DESIGNATOR = "localSettingsDesignator";
	private static final String FEDERATION_NAME = "federationName";
	private static final String FEDERATE_NAME = "federateName";
	private static final String FOM = "fom";
	private static final String MAP_FILE_PATH = "map";
	
	private final String localSettingsDesignator;
	private final String federationName;
	private final String federateName;
	private final String mapFilePath;
	
	private final String fom;

	public SimulationConfig(String fileName) throws IOException
	{
		this (new File(fileName));
	}
	
	public SimulationConfig(File file) throws IOException
	{
		Properties properties = new Properties();
		properties.load(new FileInputStream(file));
		
		localSettingsDesignator = properties.getProperty(LOCAL_SETTINGS_DESIGNATOR, "");
		federationName = properties.getProperty(FEDERATION_NAME, "SEETestEnvironment");
		federateName = properties.getProperty(FEDERATE_NAME, "MiningStation");
		fom = properties.getProperty(FOM, "OutpostBase.xml");
		
		mapFilePath = properties.getProperty(MAP_FILE_PATH, "NULL");
	}
	
	public String getLocalSettingsDesignator()
	{
		return localSettingsDesignator;
	}

	public String getFederationName()
	{
		return federationName;
	}

	public String getFederateName()
	{
		return federateName;
	}

	public String getFom()
	{
		return fom;
	}
	
	public String getMapFilePath()
	{
		return mapFilePath;
	}
}
