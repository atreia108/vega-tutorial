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

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Vector3;

import io.github.atreia108.outpost.World;
import io.github.atreia108.outpost.components.CargoComponent;
import io.github.atreia108.outpost.components.PhysicalEntityComponent;
import io.github.atreia108.outpost.components.PickupRequestComponent;
import io.github.atreia108.outpost.components.PositionComponent;
import io.github.atreia108.outpost.utils.ComponentMappers;
import io.github.atreia108.vega.components.HLAInteractionComponent;
import io.github.atreia108.vega.core.HLAInteractionManager;
import io.github.atreia108.vega.utils.VegaUtilities;

public class CargoAllocSystem extends IteratingSystem
{
	private final Engine engine = VegaUtilities.engine();
	
	private final Vector3 STORAGE_POS;
	
	public CargoAllocSystem(Vector3 storagePosition)
	{
		super(Family.all(PhysicalEntityComponent.class, PositionComponent.class, CargoComponent.class).get());

		STORAGE_POS = storagePosition.cpy();
	}
	
	@Override
	protected void processEntity(Entity entity, float deltaTime)
	{
		PositionComponent positionComponent = ComponentMappers.position.get(entity);
		PhysicalEntityComponent physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
		CargoComponent cargoComponent = ComponentMappers.cargo.get(entity);
		
		if (atDesignatedLoc(positionComponent.position))
		{
			Entity interaction = engine.createEntity();
			HLAInteractionComponent interactionComponent = engine.createComponent(HLAInteractionComponent.class);
			interactionComponent.className = "HLAinteractionRoot.CargoUpdate";
			
			CargoComponent interactionCargoComponent = engine.createComponent(CargoComponent.class);
			interactionCargoComponent.amount = cargoComponent.amount;
			
			PickupRequestComponent pickupRequestComponent = engine.createComponent(PickupRequestComponent.class);
			pickupRequestComponent.targetEntity = physicalEntityComponent.name;
			
			interaction.add(interactionComponent);
			interaction.add(interactionCargoComponent);
			interaction.add(pickupRequestComponent);
			
			if (cargoComponent.amount > 0)
			{
				entity.remove(CargoComponent.class);
				interactionCargoComponent.amount = 0;
			}
			else
			{
				int allocAmount = rng(50, 100);
				cargoComponent.amount = allocAmount;
				interactionCargoComponent.amount = allocAmount;
			}
			
			HLAInteractionManager.sendInteraction(interaction);
		}
	}
	
	private int rng(int min, int max)
	{
		return (int) ((Math.random() * (max - min)) + min);
	}
	
	private boolean atDesignatedLoc(Vector3 pos)
	{
		return (pos.idt(STORAGE_POS) || pos.idt(World.HABITAT_POS) || pos.idt(World.SITE_DELTA_POS) || pos.idt(World.SITE_UPSILON_POS) || pos.idt(World.SITE_LAMBDA_POS));
	}
}
