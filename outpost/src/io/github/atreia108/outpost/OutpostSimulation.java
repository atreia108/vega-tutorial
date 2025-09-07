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

import io.github.atreia108.outpost.components.PositionComponent;
import io.github.atreia108.outpost.systems.CargoAllocSystem;
import io.github.atreia108.outpost.systems.MovementSystem;
import io.github.atreia108.outpost.systems.WaypointAllocSystem;
import io.github.atreia108.outpost.systems.WaypointProcSystem;
import io.github.atreia108.outpost.utils.ComponentMappers;
import io.github.atreia108.vega.core.ASpaceFomSimulation;
import io.github.atreia108.vega.core.HLAObjectManager;

public class OutpostSimulation extends ASpaceFomSimulation
{
	private static final String PROJECT_DIR = "resources/Outpost.xml";

	private final World world;

	private Entity storage;
	private boolean storageDiscovered;

	public OutpostSimulation()
	{
		super(PROJECT_DIR);

		world = new World(engine);
		storageDiscovered = false;

		// Kickstart the simulation
		init();
	}

	@Override
	protected void onInit()
	{
		// Create the object instances that we need.
		world.create();
	}

	@Override
	protected void onRun()
	{
		/*
		 * We only add the systems in once we discover the Storage object instance
		 * because we need its position in the WaypointProcSystem and CargoAllocSystem.
		 */
		if (!storageDiscovered && ((storage = HLAObjectManager.getRemoteEntity("Storage")) != null))
		{
			PositionComponent storagePosition = ComponentMappers.position.get(storage);
			engine.addSystem(new WaypointAllocSystem());
			engine.addSystem(new WaypointProcSystem(storagePosition.position));
			engine.addSystem(new MovementSystem());
			engine.addSystem(new CargoAllocSystem(storagePosition.position));
			storageDiscovered = true;
		}

		/**
		 * This runs all ECS systems once.
		 * 
		 * The float value passed to the update() method signifies how many milliseconds
		 * have elapsed since the last game loop update. This is important when doing
		 * things like animation and interpolation for physics-related values, therefore
		 * determining how the updates need to happen.
		 * 
		 * We are aware that SpaceFOM simulations (in most cases) run one update per
		 * second, hence why we're using 1.0f here.
		 */
		engine.update(1.0f);
	}

	@Override
	protected void onShutdown()
	{
		// Do nothing on shutdown.
	}

	public static void main(String[] args)
	{
		new OutpostSimulation();
	}
}
