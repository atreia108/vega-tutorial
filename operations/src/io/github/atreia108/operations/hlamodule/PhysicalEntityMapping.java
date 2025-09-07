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

import java.util.HashMap;
import java.util.Map;

import hla.rti1516e.ObjectInstanceHandle;

public class PhysicalEntityMapping
{
	private final Map<ObjectInstanceHandle, String> map = new HashMap<ObjectInstanceHandle, String>();
	private final Map<String, ObjectInstanceHandle> inverseMap = new HashMap<String, ObjectInstanceHandle>();
	
	public void put(ObjectInstanceHandle handle, String id)
	{
		map.put(handle, id);
		inverseMap.put(id, handle);
	}
	
	public String translate(ObjectInstanceHandle handle)
	{
		return map.get(handle);
	}
	
	public boolean hasEntity(ObjectInstanceHandle handle)
	{
		return map.containsKey(handle);
	}
	
	public ObjectInstanceHandle translate(String id)
	{
		return inverseMap.get(id);
	}
	
	public void remove(ObjectInstanceHandle theObject)
	{
		inverseMap.remove(map.get(theObject));
		map.remove(theObject);
	}
	
	public void remove(String identifier)
	{
		map.remove(inverseMap.get(identifier));
		inverseMap.remove(identifier);
	}
}
