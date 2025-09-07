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

package io.github.atreia108.operations;

import java.io.IOException;

import hla.rti1516e.exceptions.FederateNotExecutionMember;
import hla.rti1516e.exceptions.InTimeAdvancingState;
import hla.rti1516e.exceptions.InvalidLogicalTime;
import hla.rti1516e.exceptions.LogicalTimeAlreadyPassed;
import hla.rti1516e.exceptions.NotConnected;
import hla.rti1516e.exceptions.RTIexception;
import hla.rti1516e.exceptions.RTIinternalError;
import hla.rti1516e.exceptions.RequestForTimeConstrainedPending;
import hla.rti1516e.exceptions.RequestForTimeRegulationPending;
import hla.rti1516e.exceptions.RestoreInProgress;
import hla.rti1516e.exceptions.SaveInProgress;
import io.github.atreia108.operations.hlamodule.IExecutionConfigurationListener;
import io.github.atreia108.operations.hlamodule.IHLAApplication;
import io.github.atreia108.operations.hlamodule.IPhysicalEntityListener;
import io.github.atreia108.operations.model.ExecutionConfiguration;
import io.github.atreia108.operations.model.ExecutionMode;
import io.github.atreia108.operations.model.PhysicalEntity;
import io.github.atreia108.operations.simulation.ISimulator;

public class Controller
{
	private IHLAApplication hlaApplication;
	private final ISimulator simulator = ISimulator.Factory.newSimulator(this);

	private SimulationConfig config;
	private ExecutionConfiguration exCO;
	
	public void start()
	{
		try
		{
			config = new SimulationConfig("Simulation.config");
		}
		catch (IOException e)
		{
			System.err.println("Could not read Simulation.config");
			return;
		}

		hlaApplication = IHLAApplication.Factory.newInterface(this);
		hlaApplication.addExCOListener(new IExecutionConfigurationListener()
		{

			@Override
			public void exCORootFrameName(ExecutionConfiguration exCO, String newRootFrameName)
			{
				exCO.setRootFrameName(newRootFrameName);
			}

			@Override
			public void exCORemoved(ExecutionConfiguration exCO)
			{
				exCO.setNextExecutionMode(ExecutionMode.EXEC_MODE_SHUTDOWN);
			}

			@Override
			public void exCONextExecutionModeUpdated(ExecutionConfiguration exCO, ExecutionMode newNextExecutionMode)
			{
				exCO.setNextExecutionMode(newNextExecutionMode);
			}

			@Override
			public void exCOLeastCommonTimeStepUpdated(ExecutionConfiguration exCO, long newLeastCommonTimeStep)
			{
				exCO.setLeastCommonTimeStep(newLeastCommonTimeStep);
			}

			@Override
			public void exCOCurrentExecutionModeUpdated(ExecutionConfiguration exCO, ExecutionMode newCurrentExecutionMode)
			{
				exCO.setCurrentExecutionMode(newCurrentExecutionMode);
			}

			@Override
			public void exCOAdded(Controller controller, ExecutionConfiguration exCO)
			{
				controller.addExecutionConfiguration(exCO);
			}
		});
		
		hlaApplication.addPhysicalEntityListener(new IPhysicalEntityListener()
		{

			@Override
			public void physicalEntityTypeUpdated(String id, String newType)
			{
				simulator.getPhysicalEntity(id).setType(newType);
			}

			@Override
			public void physicalEntityStatusUpdated(String id, String newStatus)
			{
				simulator.getPhysicalEntity(id).setStatus(newStatus);
			}

			@Override
			public void physicalEntityRemoved(String id)
			{
				simulator.removePhysicalEntity(id);
			}

			@Override
			public void physicalEntityPositionUpdated(String id, double[] newPosition)
			{
				simulator.getPhysicalEntity(id).setPosition(newPosition);
			}

			@Override
			public void physicalEntityNameUpdated(String id, String newName)
			{
				simulator.getPhysicalEntity(id).setName(newName);
			}

			@Override
			public void physicalEntityAdded(PhysicalEntity physicalEntity, boolean isRemote)
			{
				simulator.simulatePhysicalEntity(physicalEntity, isRemote);
			}
		});

		try
		{
			hlaApplication.start(config.getLocalSettingsDesignator(), config.getFom(), config.getFederationName(), config.getFederateName());
			PhysicalEntity storage = new PhysicalEntity("Storage", "None", "Storage", new double[] {200.0, 200.0, 20.0});
			hlaApplication.createPhysicalEntity(storage, storage.getName());
		}
		catch (RTIexception e)
		{
			System.out.println("Could not connect to the RTI using the local settings designator \"" + config.getLocalSettingsDesignator() + "\"");
			e.printStackTrace();
			return;
		}

		while (exCO.getNextExecutionMode() != ExecutionMode.EXEC_MODE_SHUTDOWN)
		{
			try
			{
				simulator.run();
				
				for (PhysicalEntity entity : simulator.getLocalPhysicalEntities())
					hlaApplication.updatePhysicalEntity(entity);
				
				hlaApplication.advanceTime();
			}
			catch (LogicalTimeAlreadyPassed | InvalidLogicalTime | InTimeAdvancingState | RequestForTimeRegulationPending | RequestForTimeConstrainedPending | SaveInProgress | RestoreInProgress | FederateNotExecutionMember | NotConnected | RTIinternalError e)
			{
				e.printStackTrace();
			}
		}
		
		terminate();
	}
	
	private void terminate()
	{
		try
		{
			hlaApplication.stop();
			System.out.println("Terminating federate execution");
		}
		catch (RTIexception e)
		{
			e.printStackTrace();
		}
	}

	public ExecutionConfiguration getExCO()
	{
		return exCO;
	}

	public void setExCO(ExecutionConfiguration exCO)
	{
		this.exCO = exCO;
	}

	public void addPhysicalEntity(PhysicalEntity physicalEntity, boolean isRemote)
	{
		simulator.simulatePhysicalEntity(physicalEntity, isRemote);
	}

	public void addExecutionConfiguration(ExecutionConfiguration exCO)
	{
		this.exCO = exCO;
	}
	
	public void sendCargoPickupRequest(String entityName, double[] waypoint)
	{
		try
		{
			hlaApplication.sendCargoPickupRequest(entityName, waypoint);
		}
		catch (FederateNotExecutionMember | NotConnected | SaveInProgress | RestoreInProgress | RTIinternalError e)
		{
			e.printStackTrace();
		}
	}
	
	public PhysicalEntity getPhysicalEntity(String identifier)
	{
		return simulator.getPhysicalEntity(identifier);
	}
}
