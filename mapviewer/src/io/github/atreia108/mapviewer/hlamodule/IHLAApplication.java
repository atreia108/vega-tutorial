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

package io.github.atreia108.mapviewer.hlamodule;

import hla.rti1516e.exceptions.ConnectionFailed;
import hla.rti1516e.exceptions.CouldNotOpenFDD;
import hla.rti1516e.exceptions.ErrorReadingFDD;
import hla.rti1516e.exceptions.FederateServiceInvocationsAreBeingReportedViaMOM;
import hla.rti1516e.exceptions.InconsistentFDD;
import hla.rti1516e.exceptions.InvalidLocalSettingsDesignator;
import hla.rti1516e.exceptions.NotConnected;
import hla.rti1516e.exceptions.RTIinternalError;
import hla.rti1516e.exceptions.RestoreInProgress;
import hla.rti1516e.exceptions.SaveInProgress;

public interface IHLAApplication
{
	/**
	 * Connect to a CRC and join federation
	 *
	 * @param localSettingsDesignator The name to load settings for or "" to load
	 *                                default settings
	 * @param fomPath                 path to FOM file
	 * @param federationName          Name of the federation to join
	 * @param federateName            The name you want for your federate
	 */
	void start(String localSettingsDesignator, String fomPath, String federationName, String federateName) throws RestoreInProgress, SaveInProgress, NotConnected, FederateServiceInvocationsAreBeingReportedViaMOM, RTIinternalError, ConnectionFailed, InvalidLocalSettingsDesignator, ErrorReadingFDD, CouldNotOpenFDD, InconsistentFDD;

	/**
	 * Resign and disconnect from CRC
	 */
	void stop() throws RTIinternalError;

	/*
	 * Interactions
	 */

	/**
	 * Add an InteractionListener to receive notifications when Interactions are
	 * received
	 * 
	 * @param listener an InteractionListener
	 */
	void addInteractionListener(IInteractionListener listener);

	/**
	 * Remove a previously added InteractionListener
	 * 
	 * @param listener
	 */
	void removeInteractionListener(IInteractionListener listener);

	/*
	 * Objects
	 */

	/**
	 * Add a PhysicalEntityListener to receive notifications of physical entities
	 * and their attributes
	 * 
	 * @param listener
	 */
	void addPhysicalEntityListener(IPhysicalEntityListener listener);

	/**
	 * Remove a previously added PhysicalEntityListener
	 * 
	 * @param listener a PhysicalEntityListener
	 */
	void removePhysicalEntityListener(IPhysicalEntityListener listener);

	public static class Factory
	{
		public static IHLAApplication newInterface()
		{
			return new IHLAApplicationImpl();
		}
	}
}
