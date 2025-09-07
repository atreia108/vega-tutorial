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
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;

import io.github.atreia108.mapviewer.model.DataModel;
import io.github.atreia108.mapviewer.model.IDataModelListener;
import io.github.atreia108.mapviewer.model.PhysicalEntity;

public class PhysicalEntityList extends JList<PhysicalEntity>
{
	private static final long serialVersionUID = 1L;

	private class PhysicalEntityRenderer extends JPanel implements ListCellRenderer<PhysicalEntity>
	{
		private static final long serialVersionUID = 1L;

		private final JLabel nameLabel = new JLabel();
		private final Marker physicalEntityMarker = new Marker();

		private final JLabel entityTypeLabel = new JLabel();
		private final JLabel entityStatusLabel = new JLabel();
		private final JLabel entityPositionLabel = new JLabel();
		private final JLabel entityCargoLabel = new JLabel();

		public PhysicalEntityRenderer()
		{
			super(new GridBagLayout());
			GridBagConstraints c = new GridBagConstraints();
			c.gridheight = 2;
			c.insets = new Insets(5, 5, 5, 5);
			add(physicalEntityMarker, c);
			c.insets = new Insets(5, 5, 5, 0);
			c.fill = GridBagConstraints.HORIZONTAL;
			c.weightx = 1;
			c.gridheight = 1;
			c.gridx = 1;
			nameLabel.setFont(nameLabel.getFont().deriveFont(12f).deriveFont(Font.BOLD));
			add(nameLabel, c);
			c.gridx = 1;
			c.insets = new Insets(0, 5, 2, 0);
			add(entityTypeLabel, c);

			// c.insets = new Insets(0, 5, 5, 0);
			c.gridy = 2;
			c.insets = new Insets(0, 5, 2, 0);
			add(entityStatusLabel, c);

			c.gridy = 3;
			c.insets = new Insets(0, 5, 2, 0);
			add(entityTypeLabel, c);

			c.gridy = 4;
			c.insets = new Insets(0, 5, 2, 0);
			add(entityPositionLabel, c);

			c.gridy = 5;
			c.insets = new Insets(0, 5, 2, 0);
			add(entityCargoLabel, c);

			setOpaque(false);
			setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.gray));
		}

		@Override
		public Component getListCellRendererComponent(JList<? extends PhysicalEntity> list, PhysicalEntity value, int index, boolean isSelected, boolean cellHasFocus)
		{
			PhysicalEntity physicalEntity = value;

			nameLabel.setText(physicalEntity.getName());

			String entityType = physicalEntity.getType();
			entityTypeLabel.setText("Type: " + (entityType == null ? "UNKNOWN" : entityType));

			String entityStatus = physicalEntity.getStatus();
			entityStatusLabel.setText("Status: " + (entityStatus == null ? "UNKNOWN" : entityStatus));

			double[] entityPos = physicalEntity.getPosition();
			entityPositionLabel.setText("Position: " + (entityPos == null ? "UNKNOWN" : ("(" + entityPos[0] + ", " + entityPos[1] + ", " + entityPos[2] + ")")));

			int cargo = physicalEntity.getCargoAmount();
			entityCargoLabel.setText("Cargo: " + cargo);

			physicalEntityMarker.setColor(physicalEntity.getColor());

			return this;
		}
	}

	private class PhysicalEntityModel extends DefaultListModel<PhysicalEntity>
	{
		private static final long serialVersionUID = 1L;

		void physicalEntityUpdated(PhysicalEntity physicalEntity)
		{
			int index = indexOf(physicalEntity);
			fireContentsChanged(this, index, index);
		}
	}

	private final PhysicalEntityModel physicalEntityModel = new PhysicalEntityModel();
	private PhysicalEntityRenderer physicalEntityRenderer;

	PhysicalEntityList(DataModel dataModel)
	{
		setModel(physicalEntityModel);
		dataModel.addListener(new IDataModelListener()
		{

			@Override
			public void updated(PhysicalEntity physicalEntity)
			{
				physicalEntityModel.physicalEntityUpdated(physicalEntity);
			}

			@Override
			public void physicalEntityRemoved(PhysicalEntity physicalEntity)
			{
				Runnable r = () -> physicalEntityModel.removeElement(physicalEntity);
				SwingUtilities.invokeLater(r);
			}

			@Override
			public void physicalEntityAdded(PhysicalEntity physicalEntity)
			{
				physicalEntityModel.addElement(physicalEntity);
			}

			@Override
			public void loadMap(BufferedImage mapImage)
			{
				// ignore
			}
		});

		physicalEntityRenderer = new PhysicalEntityRenderer();
		setCellRenderer(physicalEntityRenderer);
	}
}
