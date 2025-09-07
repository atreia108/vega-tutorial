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

package io.github.atreia108.outpost.systems;

import java.util.ArrayList;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;

import io.github.atreia108.outpost.components.CargoComponent;
import io.github.atreia108.outpost.components.MovementComponent;
import io.github.atreia108.outpost.components.PhysicalEntityComponent;
import io.github.atreia108.outpost.components.PickupRequestComponent;
import io.github.atreia108.outpost.components.NavigationComponent;
import io.github.atreia108.outpost.utils.ComponentMappers;
import io.github.atreia108.vega.components.HLAObjectComponent;
import io.github.atreia108.vega.core.HLAInteractionQueue;
import io.github.atreia108.vega.core.HLAObjectManager;
import io.github.atreia108.vega.utils.VegaUtilities;

public class WaypointAllocSystem extends IteratingSystem
{
	private final Engine engine = VegaUtilities.engine();

	public WaypointAllocSystem()
	{
		super(Family.all(PhysicalEntityComponent.class, HLAObjectComponent.class).get());
	}

	@Override
	protected void processEntity(Entity entity, float deltaTime)
	{
		PhysicalEntityComponent physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
		ArrayList<Entity> cargoRequests = HLAInteractionQueue.filter("HLAinteractionRoot.CargoPickupRequest");

		for (Entity cargoRequest : cargoRequests)
		{
			PickupRequestComponent pickupRequestComponent = ComponentMappers.pickup.get(cargoRequest);

			// Looks like our PhysicalEntity has a mission on its hands.
			if (pickupRequestComponent != null && pickupRequestComponent.targetEntity.equals(physicalEntityComponent.name) && physicalEntityComponent.status.equals("Available"))
			{
				// Set the mission waypoint for our entity to the one provided in the
				// interaction.
				NavigationComponent navigationComponent = engine.createComponent(NavigationComponent.class);
				navigationComponent.waypoint = pickupRequestComponent.waypointPosition.cpy();
				entity.add(navigationComponent);

				MovementComponent movementComponent = engine.createComponent(MovementComponent.class);
				entity.add(movementComponent);

				CargoComponent cargoComponent = engine.createComponent(CargoComponent.class);
				entity.add(cargoComponent);

				physicalEntityComponent.status = "Busy";

				HLAObjectManager.sendInstanceUpdate(entity);

				/*
				 * Tidying up: De-allocate this interaction entity because it has served its
				 * purpose. N.B. Make sure to do this every time you're done using an
				 * interaction! Interactions that are unallocated will cause the simulation to
				 * run out of memory at some point.
				 */
				HLAInteractionQueue.free(cargoRequest);
			}
		}
	}
}
