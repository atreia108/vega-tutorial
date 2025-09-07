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

import hla.rti1516e.exceptions.ConnectionFailed;
import hla.rti1516e.exceptions.CouldNotOpenFDD;
import hla.rti1516e.exceptions.ErrorReadingFDD;
import hla.rti1516e.exceptions.FederateNotExecutionMember;
import hla.rti1516e.exceptions.FederateServiceInvocationsAreBeingReportedViaMOM;
import hla.rti1516e.exceptions.FederationExecutionDoesNotExist;
import hla.rti1516e.exceptions.InTimeAdvancingState;
import hla.rti1516e.exceptions.InconsistentFDD;
import hla.rti1516e.exceptions.InvalidLocalSettingsDesignator;
import hla.rti1516e.exceptions.InvalidLogicalTime;
import hla.rti1516e.exceptions.InvalidLookahead;
import hla.rti1516e.exceptions.LogicalTimeAlreadyPassed;
import hla.rti1516e.exceptions.NotConnected;
import hla.rti1516e.exceptions.RTIinternalError;
import hla.rti1516e.exceptions.RequestForTimeConstrainedPending;
import hla.rti1516e.exceptions.RequestForTimeRegulationPending;
import hla.rti1516e.exceptions.RestoreInProgress;
import hla.rti1516e.exceptions.SaveInProgress;
import hla.rti1516e.exceptions.TimeConstrainedAlreadyEnabled;
import hla.rti1516e.exceptions.TimeRegulationAlreadyEnabled;
import io.github.atreia108.operations.Controller;
import io.github.atreia108.operations.model.PhysicalEntity;

public interface IHLAApplication
{
	/**
	 * Connect to a CRC and join the federation
	 * 
	 * @param localSettingsDesignator The name to load settings for or "" to load
	 *                                defaults
	 * @param fomPath                 Path to the FOM file
	 * @param federationName          Name of the federation to join
	 * @param federateName            The name of the federate
	 */
	void start(String localSettingsDesignator, String fomPath, String federationName, String federateName) throws RTIinternalError, ConnectionFailed, InvalidLocalSettingsDesignator, FederationExecutionDoesNotExist, NotConnected, InconsistentFDD, ErrorReadingFDD, CouldNotOpenFDD, SaveInProgress, RestoreInProgress, FederateServiceInvocationsAreBeingReportedViaMOM, InTimeAdvancingState, RequestForTimeConstrainedPending, TimeConstrainedAlreadyEnabled, InvalidLookahead, RequestForTimeRegulationPending, TimeRegulationAlreadyEnabled, LogicalTimeAlreadyPassed, InvalidLogicalTime;

	/*
	 * Resign and disconnect from CRC
	 */
	void stop() throws RTIinternalError;

	/*
	 * Interactions
	 */

	/**
	 * Send a CargoPickupRequest interaction to the federation
	 * 
	 * @param entityName The name of the entity requested for the mission
	 * @param waypoint   The location on the lunar surface from where the cargo
	 *                   should be picked up
	 */
	void sendCargoPickupRequest(String entityName, double[] waypoint) throws FederateNotExecutionMember, NotConnected, SaveInProgress, RestoreInProgress, RTIinternalError;

	/*
	 * Objects
	 */

	/**
	 * Add a listener to receive notifications of physical entities and their
	 * attributes
	 * 
	 * @param listener An IPhysicalEntityListener
	 */
	void addPhysicalEntityListener(IPhysicalEntityListener listener);

	/**
	 * Remove a previously added physical entity listener
	 * 
	 * @param listener An IPhysicalEntityListener
	 */
	void removePhysicalEntityListener(IPhysicalEntityListener listener);

	/**
	 * Add a listener to receive notifications for the ExCO object and its
	 * attributes
	 * 
	 * @param listener An IExecutionConfigurationListener
	 */
	void addExCOListener(IExecutionConfigurationListener listener);

	/**
	 * Create a new PhysicalEntity in the federation
	 * 
	 * @param physicalEntity The static state of the PhysicalEntity
	 */
	void createPhysicalEntity(PhysicalEntity state, String name) throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError;

	/**
	 * Remove a new PhysicalEntity from the federation
	 * 
	 * @param physicalEntity The static state of the PhysicalEntity
	 */
	void removePhysicalEntity(PhysicalEntity physicalEntity) throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError;

	/**
	 * Update the PhysicalEntity
	 * 
	 * @param physicalEntity The new dynamic state of the PhysicalEntity
	 */
	void updatePhysicalEntity(PhysicalEntity state) throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError;

	/**
	 * Advance federate's HLA time by one step
	 */
	void advanceTime() throws LogicalTimeAlreadyPassed, InvalidLogicalTime, InTimeAdvancingState, RequestForTimeRegulationPending, RequestForTimeConstrainedPending, SaveInProgress, RestoreInProgress, FederateNotExecutionMember, NotConnected, RTIinternalError;

	/**
	 * Remove a previously added ExCO listener
	 * 
	 * @param listener An IExecutionConfigurationListener
	 */
	void removeExCOListener(IExecutionConfigurationListener listener);

	public static class Factory
	{
		public static IHLAApplication newInterface(Controller controller)
		{
			return new IHLAApplicationImpl(controller);
		}
	}
}
