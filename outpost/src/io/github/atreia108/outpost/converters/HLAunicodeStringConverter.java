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
import hla.rti1516e.encoding.HLAunicodeString;
import io.github.atreia108.outpost.components.PhysicalEntityComponent;
import io.github.atreia108.outpost.components.PickupRequestComponent;
import io.github.atreia108.outpost.components.ReferenceFrameComponent;
import io.github.atreia108.outpost.utils.ComponentMappers;
import io.github.atreia108.vega.components.HLAObjectComponent;
import io.github.atreia108.vega.core.IMultiDataConverter;
import io.github.atreia108.vega.utils.VegaUtilities;

public class HLAunicodeStringConverter implements IMultiDataConverter
{
	private HLAunicodeString string;

	private PhysicalEntityComponent physicalEntityComponent;
	private ReferenceFrameComponent referenceFrameComponent;
	private PickupRequestComponent pickupRequestComponent;

	@Override
	public void decode(Entity entity, EncoderFactory encoderFactory, byte[] buffer, int trigger) throws DecoderException
	{
		string = encoderFactory.createHLAunicodeString();
		string.decode(buffer);

		switch (trigger)
		{
			case 0:
				physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
				if (physicalEntityComponent != null)
					physicalEntityComponent.name = string.getValue();
				break;
			case 1:
				physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
				if (physicalEntityComponent != null)
					physicalEntityComponent.type = string.getValue();
				break;
			case 2:
				physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
				if (physicalEntityComponent != null)
					physicalEntityComponent.status = string.getValue();
				break;
			case 3:
				/*
				 * Nothing to do here because the "name" attribute of the ReferenceFrame IS the
				 * instanceName in HLAObjectComponent and this is handled automatically by the
				 * framework for remote entities.
				 */
				break;
			case 4:
				referenceFrameComponent = ComponentMappers.frame.get(entity);
				if (referenceFrameComponent != null)
					referenceFrameComponent.name = string.getValue();
				break;
			case 5:
				pickupRequestComponent = ComponentMappers.pickup.get(entity);
				if (pickupRequestComponent != null)
					pickupRequestComponent.targetEntity = string.getValue();
				break;
			default:
				break;
		}
	}

	@Override
	public byte[] encode(Entity entity, EncoderFactory encoderFactory, int trigger)
	{
		string = encoderFactory.createHLAunicodeString();
		
		switch (trigger)
		{
			case 0:
				physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
				string.setValue(physicalEntityComponent.name);
				return string.toByteArray();
			case 1:
				physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
				string.setValue(physicalEntityComponent.type);
				return string.toByteArray();
			case 2:
				physicalEntityComponent = ComponentMappers.physicalEntity.get(entity);
				string.setValue(physicalEntityComponent.status);
				return string.toByteArray();
			case 3:
				HLAObjectComponent objectComponent = VegaUtilities.objectComponentMapper().get(entity);
				string.setValue(objectComponent.instanceName);
				return string.toByteArray();
			case 4:
				referenceFrameComponent = ComponentMappers.frame.get(entity);
				string.setValue(referenceFrameComponent.name);
				return string.toByteArray();
			// Case 5 is intentionally omitted because we don't send this interaction, so there's nothing for us to encode.
			case 6:
				pickupRequestComponent = ComponentMappers.pickup.get(entity);
				string.setValue(pickupRequestComponent.targetEntity);
				return string.toByteArray();
			default:
				return null;
		}
	}
}
