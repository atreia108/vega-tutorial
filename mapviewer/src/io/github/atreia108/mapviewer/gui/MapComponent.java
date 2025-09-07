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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

import io.github.atreia108.mapviewer.model.DataModel;
import io.github.atreia108.mapviewer.model.IDataModelListener;
import io.github.atreia108.mapviewer.model.PhysicalEntity;

public class MapComponent extends JLayeredPane
{
	private static final long serialVersionUID = 1L;

	private final static Integer BACKGROUND_LEVEL = 100;
	private static final Integer PHYSICAL_ENTITY_LEVEL = 300;

	private BufferedImage backgroundMap;
	
	private final Point siteUpsilon = new Point(100, 100);
	private final JLabel siteUpsilonLabel = new MapLabel("Upsilon");
	private final JPanel siteUpsilonMarker = new Marker(Color.red);
	
	private final Point siteLambda = new Point(410, 450);
	private final JLabel siteLambdaLabel = new MapLabel("Lambda");
	private final JPanel siteLambdaMarker = new Marker(Color.red);
	
	private final Point siteDelta = new Point(250, 500);
	private final JLabel siteDeltaLabel = new MapLabel("Delta");
	private final JPanel siteDeltaMarker = new Marker(Color.red);
	
	private double scale = 1.0;

	private final Map<String, PhysicalEntityPanel> physicalEntities = new HashMap<String, PhysicalEntityPanel>();
	private final Set<PhysicalEntity> physicalEntitySet = new HashSet<PhysicalEntity>();
	
	private final JScrollPane pane;

	private final JLabel noScenarioYetLabel = new JLabel("No scenario loaded yet");

	public MapComponent(DataModel dataModel, JScrollPane pane)
	{
		super();
		this.pane = pane;
		
		noScenarioYetLabel.setLocation(10, 10);
		noScenarioYetLabel.setSize(noScenarioYetLabel.getPreferredSize());
		add(noScenarioYetLabel);

		dataModel.addListener(new IDataModelListener()
		{

			@Override
			public void updated(PhysicalEntity physicalEntity)
			{
				physicalEntities.get(physicalEntity.getIdentifier()).updated();
				layoutPhysicalEntities();
			}

			@Override
			public void physicalEntityRemoved(PhysicalEntity physicalEntity)
			{
				invalidate();
				String id = physicalEntity.getIdentifier();
				remove(physicalEntities.get(id));
				physicalEntities.remove(id);
				physicalEntitySet.remove(physicalEntity);
				revalidate();
			}

			@Override
			public void physicalEntityAdded(PhysicalEntity physicalEntity)
			{
				invalidate();
				String physicalEntityIdentifier = physicalEntity.getIdentifier();
				physicalEntities.put(physicalEntityIdentifier, new PhysicalEntityPanel(physicalEntity));
				physicalEntitySet.add(physicalEntity);
				add(physicalEntities.get(physicalEntityIdentifier), PHYSICAL_ENTITY_LEVEL);
				revalidate();
			}

			@Override
			public void loadMap(BufferedImage mapImage)
			{
				remove(noScenarioYetLabel);
				backgroundMap = mapImage;
				double heightScale = ((double) pane.getViewport().getHeight()) / ((double) backgroundMap.getHeight());
				double widthScale = ((double) pane.getViewport().getWidth()) / ((double) backgroundMap.getWidth());
				scale = Math.max(widthScale, heightScale);

				siteUpsilonLabel.setLocation(65, 70);
				add(siteUpsilonLabel, BACKGROUND_LEVEL);
				siteUpsilonMarker.setLocation(siteUpsilon);
				add(siteUpsilonMarker, BACKGROUND_LEVEL);
				
				siteLambdaLabel.setLocation(370, 465);
				add(siteLambdaLabel, BACKGROUND_LEVEL);
				siteLambdaMarker.setLocation(siteLambda);
				add(siteLambdaMarker, BACKGROUND_LEVEL);
				
				siteDeltaLabel.setLocation(225, 515);
				add(siteDeltaLabel, BACKGROUND_LEVEL);
				siteDeltaMarker.setLocation(siteDelta);
				add(siteDeltaMarker, BACKGROUND_LEVEL);
				
				resize();
				revalidate();
				repaint();
			}
		});

		pane.addComponentListener(new ComponentAdapter()
		{
			@Override
			public void componentResized(ComponentEvent e)
			{
				resize();
			}
		});
	}

	private void resize()
	{
		if (backgroundMap != null)
		{
			double heightScale = ((double) pane.getViewport().getHeight()) / ((double) backgroundMap.getHeight());
			double widthScale = ((double) pane.getViewport().getWidth()) / ((double) backgroundMap.getWidth());
			scale = Math.max(widthScale, heightScale);

			if (heightScale < widthScale)
			{
				pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
				pane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
			}
			else
			{
				pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
				pane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
			}
			
			// placeSiteLocations();

			layoutPhysicalEntities();

			repaint();
		}
	}
	
	/*
	private void placeSiteLocations()
	{
		siteUpsilonMarker.setLocation(siteUpsilon);
		siteLambdaMarker.setLocation(siteLambda);
		siteDeltaMarker.setLocation(siteDelta);
	}
	*/
	
	@Override
	public Dimension getPreferredSize()
	{
		if (backgroundMap == null)
			return super.getPreferredSize();

		return new Dimension((int) (backgroundMap.getWidth() * scale), (int) (backgroundMap.getHeight() * scale));
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		// Load map
		g.setColor(Color.white);
		g.fillRect(0, 0, getWidth(), getHeight());

		if (backgroundMap != null)
			g.drawImage(backgroundMap, 0, 0, (int) (backgroundMap.getWidth() * scale), (int) (backgroundMap.getHeight() * scale), null);
		
		// layoutSitePoints(g);
	}

	private static class PhysicalEntityPanel extends Marker
	{
		private static final long serialVersionUID = 1L;
		private final PhysicalEntity physicalEntity;

		public PhysicalEntityPanel(PhysicalEntity physicalEntity)
		{
			this.physicalEntity = physicalEntity;
		}

		void updated()
		{
			setColor(physicalEntity.getColor());
		}
	}
	
	/*
	private void layoutSitePoints(Graphics g)
	{
		Graphics2D g2d = (Graphics2D) g;
		Color originalColor = g2d.getColor();
		g2d.setColor(Color.red);
		
		g2d.fillOval(0, 0, 9, 9);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.drawOval(0, 0, 9, 9);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setColor(originalColor);
	}
*/
	private void layoutPhysicalEntities()
	{
		for (String id : physicalEntities.keySet())
		{
			PhysicalEntity physicalEntity = getPhysicalEntityById(id);
			PhysicalEntityPanel physicalEntityPanel = physicalEntities.get(id);
			
			physicalEntityPanel.setLocation(physicalEntity.getX(), physicalEntity.getY());
		}
	}
	
	private PhysicalEntity getPhysicalEntityById(String id)
	{
		for (PhysicalEntity entity : physicalEntitySet)
		{
			if (entity.getIdentifier().equals(id))
				return entity;
		}
		
		return null;
	}
}