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

import hla.rti1516e.encoding.DecoderException;
import hla.rti1516e.encoding.EncoderFactory;
import hla.rti1516e.encoding.HLAinteger16LE;
import io.github.atreia108.operations.model.ExecutionMode;

public class ExecutionModeCoder
{
	
	private final HLAinteger16LE coder;
	
	public ExecutionModeCoder(EncoderFactory encoderFactory)
	{
		coder = encoderFactory.createHLAinteger16LE();
	}
	
	public byte[] encode(ExecutionMode executionMode)
	{
		coder.setValue(translate(executionMode));
		return coder.toByteArray();
	}
	
	public ExecutionMode decode(byte[] executionMode) throws DecoderException
	{
		coder.decode(executionMode);
		return ExecutionMode.find(coder.getValue());
	}
	
	private static short translate(ExecutionMode execMode)
	{
		switch (execMode)
		{
			case EXEC_MODE_UNINITIALIZED:
				return (short) 0;
			case EXEC_MODE_INITIALIZING:
				return (short) 1;
			case EXEC_MODE_RUNNING:
				return (short) 2;
			case EXEC_MODE_FREEZE:
				return (short) 3;
			case EXEC_MODE_SHUTDOWN:
				return (short) 4;
			default:
				return (short) -1;
		}
	}
}
