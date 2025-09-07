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
import hla.rti1516e.encoding.HLAfixedRecord;
import hla.rti1516e.encoding.HLAfloat64LE;
import io.github.atreia108.outpost.components.MovementComponent;
import io.github.atreia108.outpost.components.PositionComponent;
import io.github.atreia108.outpost.components.QuaternionComponent;
import io.github.atreia108.outpost.components.ReferenceFrameComponent;
import io.github.atreia108.outpost.utils.ComponentMappers;
import io.github.atreia108.vega.core.IDataConverter;

public class SpaceTimeCoordinateStateConverter implements IDataConverter
{
	private HLAfixedRecord state;
	
	private HLAfixedRecord translationalState;
	private HLAfixedArray<HLAfloat64LE> position;
	private HLAfixedArray<HLAfloat64LE> velocity;
	
	private HLAfixedRecord rotationalState;
	private HLAfixedRecord attitudeQuaternion;
	private HLAfloat64LE scalar;
	private HLAfixedArray<HLAfloat64LE> vector;
	private HLAfixedArray<HLAfloat64LE> angularVelocity;
	
	private HLAfloat64LE time;
	
	@Override
	public void decode(Entity entity, EncoderFactory encoderFactory, byte[] buffer) throws DecoderException
	{
		PositionComponent positionComponent = ComponentMappers.position.get(entity);
		MovementComponent movementComponent = ComponentMappers.movement.get(entity);
		QuaternionComponent quaternionComponent = ComponentMappers.quaternion.get(entity);
		ReferenceFrameComponent referenceFrameComponent = ComponentMappers.frame.get(entity);
		
		state = encoderFactory.createHLAfixedRecord();
		translationalState = encoderFactory.createHLAfixedRecord();
		position = encoderFactory.createHLAfixedArray(encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE());
		velocity = encoderFactory.createHLAfixedArray(encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE());
		
		rotationalState = encoderFactory.createHLAfixedRecord();
		attitudeQuaternion = encoderFactory.createHLAfixedRecord();
		scalar = encoderFactory.createHLAfloat64LE();
		vector = encoderFactory.createHLAfixedArray(encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE());
		angularVelocity = encoderFactory.createHLAfixedArray(encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE(), encoderFactory.createHLAfloat64LE());
		
		time = encoderFactory.createHLAfloat64LE();
		
		translationalState.add(position);
		translationalState.add(velocity);
		
		attitudeQuaternion.add(scalar);
		attitudeQuaternion.add(vector);
		rotationalState.add(attitudeQuaternion);
		rotationalState.add(angularVelocity);
		
		state.add(translationalState);
		state.add(rotationalState);
		state.add(time);
		
		state.decode(buffer);
		
		positionComponent.position.x = (float) position.get(0).getValue();
		positionComponent.position.y = (float) position.get(1).getValue();
		positionComponent.position.z = (float) position.get(2).getValue();
		
		movementComponent.velocity.x = (float) velocity.get(0).getValue();
		movementComponent.velocity.y = (float) velocity.get(1).getValue();
		movementComponent.velocity.z = (float) velocity.get(2).getValue();
		
		quaternionComponent.scalar = scalar.getValue();
		quaternionComponent.vector.x = (float) vector.get(0).getValue();
		quaternionComponent.vector.y = (float) vector.get(1).getValue();
		quaternionComponent.vector.z = (float) vector.get(2).getValue();
		
		referenceFrameComponent.simulatedPhysicalTime = time.getValue();
	}

	@Override
	public byte[] encode(Entity entity, EncoderFactory encoderFactory)
	{
		PositionComponent positionComponent = ComponentMappers.position.get(entity);
		MovementComponent movementComponent = ComponentMappers.movement.get(entity);
		QuaternionComponent quaternionComponent = ComponentMappers.quaternion.get(entity);
		ReferenceFrameComponent referenceFrameComponent = ComponentMappers.frame.get(entity);
		
		state = encoderFactory.createHLAfixedRecord();
		translationalState = encoderFactory.createHLAfixedRecord();
		position = encoderFactory.createHLAfixedArray(
				encoderFactory.createHLAfloat64LE(positionComponent.position.x),
				encoderFactory.createHLAfloat64LE(positionComponent.position.y),
				encoderFactory.createHLAfloat64LE(positionComponent.position.z));
		
		// A plausible case is if an entity is stationary and so it won't have a MovementComponent (SurfaceHabitat in our example).
		// We're using a fallback values for when this occurs, thus mitigating any nasty Null Pointer exceptions. 
		if (movementComponent != null)
		{
			velocity = encoderFactory.createHLAfixedArray(
					encoderFactory.createHLAfloat64LE(movementComponent.velocity.x),
					encoderFactory.createHLAfloat64LE(movementComponent.velocity.y),
					encoderFactory.createHLAfloat64LE(movementComponent.velocity.z));
			
			angularVelocity = encoderFactory.createHLAfixedArray(
					encoderFactory.createHLAfloat64LE(movementComponent.angularVelocity.x),
					encoderFactory.createHLAfloat64LE(movementComponent.angularVelocity.y),
					encoderFactory.createHLAfloat64LE(movementComponent.angularVelocity.z));
		}
		else
		{
			velocity = encoderFactory.createHLAfixedArray(
					encoderFactory.createHLAfloat64LE(0.0),
					encoderFactory.createHLAfloat64LE(0.0),
					encoderFactory.createHLAfloat64LE(0.0));
			
			angularVelocity = encoderFactory.createHLAfixedArray(
					encoderFactory.createHLAfloat64LE(0.0),
					encoderFactory.createHLAfloat64LE(0.0),
					encoderFactory.createHLAfloat64LE(0.0));
		}
		
		
		rotationalState = encoderFactory.createHLAfixedRecord();
		attitudeQuaternion = encoderFactory.createHLAfixedRecord();
		scalar = encoderFactory.createHLAfloat64LE(quaternionComponent.scalar);
		vector = encoderFactory.createHLAfixedArray(
				encoderFactory.createHLAfloat64LE(quaternionComponent.vector.x),
				encoderFactory.createHLAfloat64LE(quaternionComponent.vector.y),
				encoderFactory.createHLAfloat64LE(quaternionComponent.vector.z));
		
		time = encoderFactory.createHLAfloat64LE(referenceFrameComponent.simulatedPhysicalTime);
		
		translationalState.add(position);
		translationalState.add(velocity);
		
		attitudeQuaternion.add(scalar);
		attitudeQuaternion.add(vector);
		rotationalState.add(attitudeQuaternion);
		rotationalState.add(angularVelocity);
		
		state.add(translationalState);
		state.add(rotationalState);
		state.add(time);
		
		return state.toByteArray();
	}

}
