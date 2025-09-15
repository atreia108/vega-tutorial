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

package io.github.atreia108.outpost;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.PooledEngine;
import com.badlogic.gdx.math.Vector3;

import io.github.atreia108.outpost.components.MovementComponent;
import io.github.atreia108.outpost.components.PhysicalEntityComponent;
import io.github.atreia108.outpost.components.PositionComponent;
import io.github.atreia108.outpost.components.QuaternionComponent;
import io.github.atreia108.outpost.components.ReferenceFrameComponent;
import io.github.atreia108.vega.components.HLAObjectComponent;
import io.github.atreia108.vega.core.HLAObjectManager;

public class World
{
	private PooledEngine engine;
	
	public static final Vector3 HABITAT_POS = new Vector3(290.0f, 300.0f, 0.0f);
	public static final Vector3 ROVER1_START_POS = new Vector3(285.0f, 310.0f, 0.0f);
	public static final Vector3 ROVER2_START_POS = new Vector3(300.0f, 295.0f, 0.0f);
	public static final Vector3 SITE_DELTA_POS = new Vector3(250.0f, 500.0f, 10.0f);
	public static final Vector3 SITE_LAMBDA_POS = new Vector3(410.0f, 450.0f, 30.0f);
	public static final Vector3 SITE_UPSILON_POS = new Vector3(100.0f, 100.0f, 20.0f);
	
	public World(PooledEngine engine)
	{
		this.engine = engine;
	}
	
	public void create()
	{
		Entity habitat = createSurfaceHabitat(HABITAT_POS);
		// Place the rovers close to the surface habitat
		Entity rover1= createLunarRover("Rover One", ROVER1_START_POS);
		Entity rover2 = createLunarRover("Rover Two", ROVER2_START_POS);
		
		HLAObjectManager.registerInstance(habitat);
		HLAObjectManager.registerInstance(rover1);
		HLAObjectManager.registerInstance(rover2);
		
		engine.addEntity(habitat);
		engine.addEntity(rover1);
		engine.addEntity(rover2);
	}
	
	public Entity createSurfaceHabitat(Vector3 startPosition)
	{
		Entity habitat = engine.createEntity();
		
		PositionComponent positionComponent = engine.createComponent(PositionComponent.class);
		positionComponent.position = startPosition.cpy();
		
		ReferenceFrameComponent referenceFrameComponent = engine.createComponent(ReferenceFrameComponent.class);
		referenceFrameComponent.name = "AitkenBasinLocalFixed";
		
		PhysicalEntityComponent physicalEntityComponent = engine.createComponent(PhysicalEntityComponent.class);
		physicalEntityComponent.name = "Habitat";
		physicalEntityComponent.type = "SurfaceHabitat";
		physicalEntityComponent.status = "None";
		
		QuaternionComponent quaternionComponent = engine.createComponent(QuaternionComponent.class);
		
		HLAObjectComponent objectComponent = engine.createComponent(HLAObjectComponent.class);
		objectComponent.className = "HLAobjectRoot.PhysicalEntity";
		objectComponent.instanceName = "Habitat";
		
		habitat.add(positionComponent);
		habitat.add(referenceFrameComponent);
		habitat.add(physicalEntityComponent);
		habitat.add(quaternionComponent);
		habitat.add(objectComponent);
		
		return habitat;
	}
	
	public Entity createLunarRover(String roverName, Vector3 startPosition)
	{
		Entity lunarRover = engine.createEntity();
		
		PositionComponent positionComponent = engine.createComponent(PositionComponent.class);
		positionComponent.position = startPosition.cpy();
		
		ReferenceFrameComponent referenceFrameComponent = engine.createComponent(ReferenceFrameComponent.class);
		referenceFrameComponent.name = "AitkenBasinLocalFixed";
		
		PhysicalEntityComponent physicalEntityComponent = engine.createComponent(PhysicalEntityComponent.class);
		physicalEntityComponent.name = roverName;
		physicalEntityComponent.status = "Available";
		physicalEntityComponent.type = "LunarRover";
		
		QuaternionComponent quaternionComponent = engine.createComponent(QuaternionComponent.class);
		MovementComponent movementComponent = engine.createComponent(MovementComponent.class);
		
		HLAObjectComponent objectComponent = engine.createComponent(HLAObjectComponent.class);
		objectComponent.className = "HLAobjectRoot.PhysicalEntity";
		objectComponent.instanceName = roverName;
		
		lunarRover.add(positionComponent);
		lunarRover.add(referenceFrameComponent);
		lunarRover.add(physicalEntityComponent);
		lunarRover.add(quaternionComponent);
		lunarRover.add(movementComponent);
		lunarRover.add(objectComponent);
		
		return lunarRover;
	}
}
