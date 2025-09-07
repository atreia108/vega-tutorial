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

package io.github.atreia108.outpost.converters;

import com.badlogic.ashley.core.Entity;

import hla.rti1516e.encoding.DecoderException;
import hla.rti1516e.encoding.EncoderFactory;
import hla.rti1516e.encoding.HLAfixedArray;
import hla.rti1516e.encoding.HLAfloat64LE;
import io.github.atreia108.outpost.components.PickupRequestComponent;
import io.github.atreia108.outpost.utils.ComponentMappers;
import io.github.atreia108.vega.core.IDataConverter;

public class CargoWaypointConverter implements IDataConverter
{
	private HLAfixedArray<HLAfloat64LE> position;

	@Override
	public void decode(Entity entity, EncoderFactory encoderFactory, byte[] buffer) throws DecoderException
	{
		position = encoderFactory.createHLAfixedArray(encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE());
		position.decode(buffer);
		
		PickupRequestComponent pickupRequestComponent = ComponentMappers.pickup.get(entity);
		pickupRequestComponent.waypointPosition.x = (float) position.get(0).getValue();
		pickupRequestComponent.waypointPosition.y = (float) position.get(1).getValue();
		pickupRequestComponent.waypointPosition.z = (float) position.get(2).getValue();
	}

	@Override
	public byte[] encode(Entity entity, EncoderFactory encoderFactory)
	{
		PickupRequestComponent pickupRequestComponent = ComponentMappers.pickup.get(entity);
		position.get(0).setValue(pickupRequestComponent.waypointPosition.x);
		position.get(1).setValue(pickupRequestComponent.waypointPosition.y);
		position.get(2).setValue(pickupRequestComponent.waypointPosition.z);
		
		return position.toByteArray();
	}

}
