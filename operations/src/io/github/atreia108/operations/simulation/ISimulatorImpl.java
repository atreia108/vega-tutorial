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

package io.github.atreia108.operations.simulation;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import io.github.atreia108.operations.Controller;
import io.github.atreia108.operations.model.PhysicalEntity;

public class ISimulatorImpl implements ISimulator
{
	private final Map<String, PhysicalEntity> physicalEntities = new HashMap<String, PhysicalEntity>();
	private final Map<String, PhysicalEntity> remotePhysicalEntities = new HashMap<String, PhysicalEntity>();

	private static final double[] SITE_DELTA_POS = new double[] { 250.0f, 500.0f, 10.0f };
	private static final double[] SITE_LAMBDA_POS = new double[] { 410.0f, 450.0f, 30.0f };
	private static final double[] SITE_UPSILON_POS = new double[] { 100.0f, 100.0f, 20.0f };

	private Set<PhysicalEntity> jobSet = new HashSet<PhysicalEntity>();
	private int jobLifetime = 0;
	
	private final Controller controller;
	private final Random rng;

	public ISimulatorImpl(Controller controller)
	{
		this.controller = controller;
		rng = new Random();
	}

	@Override
	public void simulatePhysicalEntity(PhysicalEntity physicalEntity, boolean isRemote)
	{
		if (isRemote)
			remotePhysicalEntities.put(physicalEntity.getIdentifier(), physicalEntity);
		else
			physicalEntities.put(physicalEntity.getIdentifier(), physicalEntity);
	}

	@Override
	public void run()
	{
		if (jobLifetime < 10)
			++jobLifetime;
		else
		{
			jobLifetime = 0;
			jobSet.clear();
		}
		
		for (PhysicalEntity physicalEntity : remotePhysicalEntities.values())
		{
			if (initialized(physicalEntity))
			{
				if (physicalEntity.getType().equals("LunarRover") && physicalEntity.getStatus().equals("Available") && !jobSet.contains(physicalEntity))
				{
					// Assign a job
					int destination = rng.nextInt(0, 3);
					double[] coordinates = translateWaypoint(destination);
					jobSet.add(physicalEntity);
					controller.sendCargoPickupRequest(physicalEntity.getName(), coordinates);
					
					jobLifetime = 0;
				}
			}
		}
	}

	private boolean initialized(PhysicalEntity physicalEntity)
	{
		if (physicalEntity.getName() != null && physicalEntity.getStatus() != null && physicalEntity.getType() != null && physicalEntity.getPosition() != null)
			return true;
		else
			return false;
	}

	private double[] translateWaypoint(int code)
	{
		switch (code)
		{
			case 0:
				return SITE_DELTA_POS;
			case 1:
				return SITE_LAMBDA_POS;
			case 2:
				return SITE_UPSILON_POS;
			default:
				return null;
		}
	}

	/*
	private String translateWaypoint(double[] waypoint)
	{
		if (waypoint[0] == 250.0f && waypoint[1] == 500.0f && waypoint[2] == 10.0f)
			return "SITE DELTA";
		else if (waypoint[0] == 410.0f && waypoint[1] == 450.0f && waypoint[2] == 30.0f)
			return "SITE LAMBDA";
		else
			return "SITE UPSILON";
	}
	*/
	
	@Override
	public PhysicalEntity getPhysicalEntity(String identifier)
	{
		PhysicalEntity physicalEntity = physicalEntities.get(identifier);

		if (physicalEntity != null)
			return physicalEntity;
		else
			return remotePhysicalEntities.get(identifier);
	}

	@Override
	public Collection<PhysicalEntity> getLocalPhysicalEntities()
	{
		return physicalEntities.values();
	}

	@Override
	public Collection<PhysicalEntity> getRemotePhysicalEntities()
	{
		return remotePhysicalEntities.values();
	}

	@Override
	public void removePhysicalEntity(String identifier)
	{
		if (physicalEntities.get(identifier) != null)
			physicalEntities.remove(identifier);
		else if (remotePhysicalEntities.get(identifier) != null)
			remotePhysicalEntities.remove(identifier);
	}
}
