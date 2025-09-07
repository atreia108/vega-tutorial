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

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Vector3;

import io.github.atreia108.outpost.World;
import io.github.atreia108.outpost.components.MovementComponent;
import io.github.atreia108.outpost.components.NavigationComponent;
import io.github.atreia108.outpost.components.PhysicalEntityComponent;
import io.github.atreia108.outpost.components.PositionComponent;
import io.github.atreia108.outpost.utils.ComponentMappers;
import io.github.atreia108.vega.core.HLAObjectManager;

public class WaypointProcSystem extends IteratingSystem
{
	// The speed at which the physical entity must move after being granted a
	// waypoint.
	private final float VELOCITY_FACTOR = 5;
	private final Vector3 STORAGE_POS;

	public WaypointProcSystem(Vector3 storagePosition)
	{
		super(Family.all(PhysicalEntityComponent.class, PositionComponent.class, NavigationComponent.class, MovementComponent.class).get());
		STORAGE_POS = storagePosition.cpy();
	}

	@Override
	protected void processEntity(Entity entity, float deltaTime)
	{
		PositionComponent positionComponent = ComponentMappers.position.get(entity);
		MovementComponent movementComponent = ComponentMappers.movement.get(entity);
		NavigationComponent navigationComponent = ComponentMappers.navigation.get(entity);
		PhysicalEntityComponent physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);

		// We've arrived at our destination: there's three possibilities now.
		// #1: We have cargo that needs to be taken to Storage, so we need a new
		// waypoint for it.
		// #2: We just dropped off cargo and are ready to return home i.e., the Habitat
		// #3: We reached home and no more waypoints need to be set for now.
		if (navigationComponent.waypoint.idt(positionComponent.position))
		{
			if (ComponentMappers.cargo.get(entity) != null)
			{
				navigationComponent.waypoint = STORAGE_POS;
			}
			else if (physicalEntityComponent.status.equals("Busy"))
			{
				navigationComponent.waypoint = World.HABITAT_POS;
				physicalEntityComponent.status = "Returning";
			}
			else
			{
				entity.remove(MovementComponent.class);
				entity.remove(NavigationComponent.class);
				physicalEntityComponent.status = "Available";

				// Notify that this entity is ready to receive another mission.
				HLAObjectManager.sendInstanceUpdate(entity);
				
				// Return early to avoid a NullPointerException.
				return;
			}
		}

		// Determine whether the x-coordinate position we need to travel to is HIGHER or
		// LOWER from our current position.
		// If it's higher, then our velocity is +5 units, if it's lower then -5 units.
		// Otherwise, we've reached our intended coordinate so we stay where we are.
		// These instructions apply to all three axes.
		if (navigationComponent.waypoint.x > positionComponent.position.x)
		{
			movementComponent.velocity.x = VELOCITY_FACTOR;
		}
		else if (navigationComponent.waypoint.x < positionComponent.position.x)
		{
			movementComponent.velocity.x = -VELOCITY_FACTOR;
		}
		else
		{
			movementComponent.velocity.x = 0;
		}

		if (navigationComponent.waypoint.y > positionComponent.position.y)
		{
			movementComponent.velocity.y = VELOCITY_FACTOR;
		}
		else if (navigationComponent.waypoint.y < positionComponent.position.y)
		{
			movementComponent.velocity.y = -VELOCITY_FACTOR;
		}
		else
		{
			movementComponent.velocity.y = 0;
		}
		
		if (navigationComponent.waypoint.z > positionComponent.position.z)
		{
			movementComponent.velocity.z = VELOCITY_FACTOR;
		}
		else if (navigationComponent.waypoint.z < positionComponent.position.z)
		{
			movementComponent.velocity.z = -VELOCITY_FACTOR;
		}
		else
		{
			movementComponent.velocity.z = 0;
		}
	}
}
