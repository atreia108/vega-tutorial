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

package io.github.atreia108.mapviewer.gui;

import java.awt.BorderLayout;
import java.awt.Container;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;

import io.github.atreia108.mapviewer.model.DataModel;

public class MapFrame extends JFrame
{
	private static final long serialVersionUID = 1L;
	
	public MapFrame(DataModel dataModel)
	{
		final JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
		int dividerLocation = 200;
		int frameWidth = 800;
		int frameHeight = 600;
		
		final boolean isMacOSX = System.getProperty("os.name", "").toLowerCase().startsWith("mac");
		if (isMacOSX)
		{
			dividerLocation += 100;
			frameWidth += 100;
		}
		
		mainSplit.add(new JScrollPane(new PhysicalEntityList(dataModel)));
		
		JScrollPane pane = new JScrollPane();
		MapComponent mapComponent = new MapComponent(dataModel, pane);
		pane.getViewport().setView(mapComponent);
		mainSplit.add(pane);
		mainSplit.setDividerLocation(dividerLocation);
		
		Container contentPane = getRootPane().getContentPane();
		contentPane.setLayout(new BorderLayout());
		contentPane.add(mainSplit, BorderLayout.CENTER);
		
		setTitle("Vega Tutorial - Map Viewer");
		setSize(frameWidth, frameHeight);
		
		// Since there is no scaling support for markers at the moment, window resizing is better off being unavailable.
		setResizable(false);
	}
}
