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

package io.github.atreia108.operations.hlamodule;

import io.github.atreia108.operations.model.PhysicalEntity;

public interface IPhysicalEntityListener
{
	/**
	 * Called when a new PhysicalEntity is discovered by IHLAApplication.
	 * 
	 * @param physicalEntity 	The discovered PhysicalEntity
	 * @param isRemote			Whether the entity is local or remote
	 */
	void physicalEntityAdded(PhysicalEntity physicalEntity, boolean isRemote);
	
	/**
	 * Called when a PhysicalEntity is removed from the federation.
	 * 
	 * @param physicalEntity The identifier for the removed PhysicalEntity
	 */
	void physicalEntityRemoved(String id);
	
	/**
	 * Called when the name attribute of a PhysicalEntity is updated.
	 * 
	 * @param physicalEntity	The id of the PhysicalEntity whose name is updated
	 * @param newName 			The new name attribute value
	 */
	void physicalEntityNameUpdated(String id, String newName);
	
	/**
	 * Called when the status attribute of a PhysicalEntity is updated.
	 * 
	 * @param id			The id of the PhysicalEntity whose status is updated
	 * @param newStatus		The new status attribute value
	 */
	void physicalEntityStatusUpdated(String id, String newStatus);
	
	/**
	 * Called when the type attribute of a PhysicalEntity is updated.
	 * 
	 * @param id		The id of the PhysicalEntity whose type is updated
	 * @param newType	The new type attribute value
	 */
	void physicalEntityTypeUpdated(String id, String newType);
	
	/**
	 * Called when the position attribute of a PhysicalEntity is updated.
	 * 
	 * @param id			The id of the PhysicalEntity whose position is updated
	 * @param newPosition	The new position attribute value
	 */
	void physicalEntityPositionUpdated(String id, double[] newPosition);
}
