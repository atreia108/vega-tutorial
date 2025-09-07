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

package io.github.atreia108.outpost.utils;

import com.badlogic.ashley.core.ComponentMapper;

import io.github.atreia108.outpost.components.CargoComponent;
import io.github.atreia108.outpost.components.MovementComponent;
import io.github.atreia108.outpost.components.PhysicalEntityComponent;
import io.github.atreia108.outpost.components.PickupRequestComponent;
import io.github.atreia108.outpost.components.PositionComponent;
import io.github.atreia108.outpost.components.QuaternionComponent;
import io.github.atreia108.outpost.components.ReferenceFrameComponent;
import io.github.atreia108.outpost.components.NavigationComponent;

public class ComponentMappers
{
	public static ComponentMapper<PositionComponent> position = ComponentMapper.getFor(PositionComponent.class);
	public static ComponentMapper<ReferenceFrameComponent> frame = ComponentMapper.getFor(ReferenceFrameComponent.class);
	public static ComponentMapper<MovementComponent> movement = ComponentMapper.getFor(MovementComponent.class);
	public static ComponentMapper<PhysicalEntityComponent> physicalEntity = ComponentMapper.getFor(PhysicalEntityComponent.class);
	public static ComponentMapper<QuaternionComponent> quaternion = ComponentMapper.getFor(QuaternionComponent.class);
	public static ComponentMapper<CargoComponent> cargo = ComponentMapper.getFor(CargoComponent.class);
	public static ComponentMapper<NavigationComponent> navigation = ComponentMapper.getFor(NavigationComponent.class);
	public static ComponentMapper<PickupRequestComponent> pickup = ComponentMapper.getFor(PickupRequestComponent.class);
}
