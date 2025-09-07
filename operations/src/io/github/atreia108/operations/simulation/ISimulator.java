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

import io.github.atreia108.operations.Controller;
import io.github.atreia108.operations.model.PhysicalEntity;

public interface ISimulator
{
	/**
	 * Adds a physical entity to the simulation.
	 * 
	 * @param physicalEntity A collection of parameters describing a physical entity
	 * @param isRemote	Whether the entity is a remote or local one
	 */
	void simulatePhysicalEntity(PhysicalEntity physicalEntity, boolean isRemote);
	
	/**
	 * Run simulation logic
	 */
	void run();
	
	/**
	 * Get a PhysicalEntity
	 * 
	 * @param identifier The PhysicalEntity identifier
	 */
	PhysicalEntity getPhysicalEntity(String identifier);
	
	/**
	 * Get all locally simulated physical entities
	 * 
	 * @return A collection of physical entities
	 */
	Collection<PhysicalEntity> getLocalPhysicalEntities();
	
	/**
	 * Get all remote physical entities
	 * 
	 * @return A collection of remote physical entities
	 */
	Collection<PhysicalEntity> getRemotePhysicalEntities();
	
	/**
	 * Remove a previously added physical entity from the simulator
	 * 
	 * @param physicalEntity The PhysicalEntity
	 */
	void removePhysicalEntity(String identifier);
	
	public static class Factory
	{
		public static ISimulator newSimulator(Controller controller)
		{
			return new ISimulatorImpl(controller);
		}
	}
}
