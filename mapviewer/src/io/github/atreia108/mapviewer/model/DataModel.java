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

package io.github.atreia108.mapviewer.model;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class DataModel
{
	private final List<IDataModelListener> listeners = new CopyOnWriteArrayList<IDataModelListener>();
	
	private final Map<String, PhysicalEntity> physicalEntities = new HashMap<String, PhysicalEntity>();
	
	public void addListener(IDataModelListener physicalEntityListener)
	{
		listeners.add(physicalEntityListener);
	}
	
	public void physicalEntityAdded(PhysicalEntity physicalEntity)
	{
		physicalEntities.put(physicalEntity.getIdentifier(), physicalEntity);
		for (IDataModelListener listener : listeners)
			listener.physicalEntityAdded(physicalEntity);
	}
	
	public void physicalEntityRemoved(String id)
	{
		PhysicalEntity physicalEntity = physicalEntities.get(id);
		physicalEntities.remove(id);
		for (IDataModelListener listener : listeners)
			listener.physicalEntityRemoved(physicalEntity);
	}
	
	public void physicalEntityNameUpdated(String id, String name)
	{
		physicalEntities.get(id).setName(name);
		firePhysicalEntityUpdated(id);
	}
	
	public void physicalEntityTypeUpdated(String id, String type)
	{
		physicalEntities.get(id).setType(type);
		firePhysicalEntityUpdated(id);
	}
	
	public void physicalEntityStatusUpdated(String id, String status)
	{
		physicalEntities.get(id).setStatus(status);
		firePhysicalEntityUpdated(id);
	}
	
	public void physicalEntityPositionUpdated(String id, double[] position)
	{
		PhysicalEntity physicalEntity = physicalEntities.get(id);
		// physicalEntity.setX((int) position[0]);
		// physicalEntity.setY((int) position[1]);
		
		physicalEntity.setPosition(position);
		firePhysicalEntityUpdated(id);
	}
	
	public void firePhysicalEntityUpdated(String id)
	{
		PhysicalEntity physicalEntity = physicalEntities.get(id);
		for (IDataModelListener listener : listeners)
			listener.updated(physicalEntity);
	}
	
	public String getPhysicalEntityId(String physicalEntityName)
	{
		for (PhysicalEntity physicalEntity : physicalEntities.values())
		{
			if (physicalEntity.getName().equals(physicalEntityName))
				return physicalEntity.getIdentifier();
		}
		
		return null;
	}
	
	public void physicalEntityCargoUpdated(String id, int cargoAmount)
	{
		physicalEntities.get(id).setCargoAmount(cargoAmount);
	}
	
	public void loadMap(BufferedImage image)
	{
		for (IDataModelListener l : listeners)
			l.loadMap(image);
	}
}
