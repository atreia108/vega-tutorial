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

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.UIManager;

import hla.rti1516e.exceptions.RTIexception;
import io.github.atreia108.mapviewer.gui.MapFrame;
import io.github.atreia108.mapviewer.hlamodule.IHLAApplication;
import io.github.atreia108.mapviewer.hlamodule.IInteractionListener;
import io.github.atreia108.mapviewer.hlamodule.IPhysicalEntityListener;
import io.github.atreia108.mapviewer.model.DataModel;
import io.github.atreia108.mapviewer.model.PhysicalEntity;

public class MapViewer
{
	private final DataModel dataModel = new DataModel();

	public MapViewer()
	{
		try
		{
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		}
		catch (Throwable e)
		{
			System.err.println("Failed to set Look & Feel: " + e.toString());
		}

		final MapFrame frame = new MapFrame(dataModel);
		frame.setVisible(true);

		final SimulationConfig config;
		try
		{
			config = new SimulationConfig("Simulation.config");
			
		}
		catch (IOException e)
		{
			System.out.println("Could not read Simulation.config");
			return;
		}
		
		String mapImagePath = config.getMapFilePath();
		try
		{
			if (!mapImagePath.equals("NULL"))
			{
				BufferedImage image = ImageIO.read(new File(mapImagePath));
				dataModel.loadMap(image);
				System.out.println("Loaded background image for the simulation scenario");
			}
		}
		catch (IOException e)
		{
			System.out.println("Failed to load scenario image from " + mapImagePath);
		}
		
		final IHLAApplication hlaApplication = IHLAApplication.Factory.newInterface();
		frame.addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing(WindowEvent e)
			{
				try
				{
					hlaApplication.stop();
					System.exit(0);
				}
				catch (RTIexception ignored)
				{
				}
			}
		});
		
		hlaApplication.addInteractionListener(new IInteractionListener()
		{
			
			@Override
			public void receivedCargoUpdate(String entityName, int amount)
			{
				String entityId = dataModel.getPhysicalEntityId(entityName);
				if (entityId != null)
					dataModel.physicalEntityCargoUpdated(entityId, amount);
			}
		});
		
		hlaApplication.addPhysicalEntityListener(new IPhysicalEntityListener()
		{
			
			@Override
			public void physicalEntityTypeUpdated(String id, String type)
			{
				dataModel.physicalEntityTypeUpdated(id, type);
			}
			
			@Override
			public void physicalEntityStatusUpdated(String id, String status)
			{
				dataModel.physicalEntityStatusUpdated(id, status);
			}
			
			@Override
			public void physicalEntityRemoved(String id)
			{
				dataModel.physicalEntityRemoved(id);
			}
			
			@Override
			public void physicalEntityPositionUpdated(String id, double[] position)
			{
				dataModel.physicalEntityPositionUpdated(id, position);
			}
			
			@Override
			public void physicalEntityNameUpdated(String id, String name)
			{
				dataModel.physicalEntityNameUpdated(id, name);
			}
			
			@Override
			public void physicalEntityAdded(PhysicalEntity physicalEntity)
			{
				dataModel.physicalEntityAdded(physicalEntity);
			}
		});
		
		try
		{
			hlaApplication.start(config.getLocalSettingsDesignator(), config.getFom(), config.getFederationName(), config.getFederateName());
		}
		catch (RTIexception e) {
			System.out.println("Could not connect to the RTI using the local settings designator \"" + config.getLocalSettingsDesignator() + "\"");
			e.printStackTrace();
			System.exit(0);
		}
	}

	public static void main(String[] args)
	{
		new MapViewer();
	}
}
