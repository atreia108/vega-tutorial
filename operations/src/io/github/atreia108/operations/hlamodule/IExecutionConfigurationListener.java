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

import io.github.atreia108.operations.Controller;
import io.github.atreia108.operations.model.ExecutionConfiguration;
import io.github.atreia108.operations.model.ExecutionMode;

public interface IExecutionConfigurationListener
{
	/**
	 * Called when the ExCO object is discovered by IHLAApplication.
	 * 
	 * @param The controller where a new ExCO is to be created
	 * @param The discovered ExCO object
	 */
	void exCOAdded(Controller controller, ExecutionConfiguration exCO);
	
	/**
	 * Called when the ExCO is removed from the federation.
	 * 
	 * @param exCO	The ExCO object
	 */
	void exCORemoved(ExecutionConfiguration exCO);
	
	/**
	 * Called when the root_frame_name attribute of the ExCO is updated.
	 * 
	 * @param exCO				The ExCO object
	 * @param newRootFrameName	the new root_frame_name attribute value
	 */
	void exCORootFrameName(ExecutionConfiguration exCO, String newRootFrameName);
	
	/**
	 * Called when the current_execution_mode attribute of the ExCO is updated.
	 * 
	 * @param exCO						The ExCO object
	 * @param newCurrentExecutionMode	The new current_execution_mode attribute value
	 */
	void exCOCurrentExecutionModeUpdated(ExecutionConfiguration exCO, ExecutionMode newCurrentExecutionMode);
	
	/**
	 * Called when the next_execution_mode attribute of the ExCO is updated.
	 * 
	 * @param exCO					The ExCO object
	 * @param newNextExecutionMode	The new next_execution_mode attribute value
	 */
	void exCONextExecutionModeUpdated(ExecutionConfiguration exCO, ExecutionMode newNextExecutionMode);
	
	/**
	 * Called when the least_common_time_step attribute of the ExCO is updated.
	 * 
	 * @param exCO						The ExCO object
	 * @param newLeastCommonTimeStep	The least_common_time_step attribute value
	 */
	void exCOLeastCommonTimeStepUpdated(ExecutionConfiguration exCO, long newLeastCommonTimeStep);
}
