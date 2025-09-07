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

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import hla.rti1516e.AttributeHandle;
import hla.rti1516e.AttributeHandleSet;
import hla.rti1516e.AttributeHandleValueMap;
import hla.rti1516e.CallbackModel;
import hla.rti1516e.FederateHandle;
import hla.rti1516e.InteractionClassHandle;
import hla.rti1516e.LogicalTime;
import hla.rti1516e.LogicalTimeFactoryFactory;
import hla.rti1516e.MessageRetractionHandle;
import hla.rti1516e.NullFederateAmbassador;
import hla.rti1516e.ObjectClassHandle;
import hla.rti1516e.ObjectInstanceHandle;
import hla.rti1516e.OrderType;
import hla.rti1516e.ParameterHandle;
import hla.rti1516e.ParameterHandleValueMap;
import hla.rti1516e.RTIambassador;
import hla.rti1516e.ResignAction;
import hla.rti1516e.RtiFactory;
import hla.rti1516e.RtiFactoryFactory;
import hla.rti1516e.TimeQueryReturn;
import hla.rti1516e.TransportationTypeHandle;
import hla.rti1516e.encoding.DecoderException;
import hla.rti1516e.encoding.EncoderFactory;
import hla.rti1516e.exceptions.AlreadyConnected;
import hla.rti1516e.exceptions.AttributeNotDefined;
import hla.rti1516e.exceptions.AttributeNotOwned;
import hla.rti1516e.exceptions.CallNotAllowedFromWithinCallback;
import hla.rti1516e.exceptions.ConnectionFailed;
import hla.rti1516e.exceptions.CouldNotCreateLogicalTimeFactory;
import hla.rti1516e.exceptions.CouldNotOpenFDD;
import hla.rti1516e.exceptions.DeletePrivilegeNotHeld;
import hla.rti1516e.exceptions.ErrorReadingFDD;
import hla.rti1516e.exceptions.FederateAlreadyExecutionMember;
import hla.rti1516e.exceptions.FederateInternalError;
import hla.rti1516e.exceptions.FederateIsExecutionMember;
import hla.rti1516e.exceptions.FederateNameAlreadyInUse;
import hla.rti1516e.exceptions.FederateNotExecutionMember;
import hla.rti1516e.exceptions.FederateOwnsAttributes;
import hla.rti1516e.exceptions.FederateServiceInvocationsAreBeingReportedViaMOM;
import hla.rti1516e.exceptions.FederatesCurrentlyJoined;
import hla.rti1516e.exceptions.FederationExecutionAlreadyExists;
import hla.rti1516e.exceptions.FederationExecutionDoesNotExist;
import hla.rti1516e.exceptions.IllegalName;
import hla.rti1516e.exceptions.InTimeAdvancingState;
import hla.rti1516e.exceptions.InconsistentFDD;
import hla.rti1516e.exceptions.InteractionClassNotDefined;
import hla.rti1516e.exceptions.InteractionClassNotPublished;
import hla.rti1516e.exceptions.InteractionParameterNotDefined;
import hla.rti1516e.exceptions.InvalidInteractionClassHandle;
import hla.rti1516e.exceptions.InvalidLocalSettingsDesignator;
import hla.rti1516e.exceptions.InvalidLogicalTime;
import hla.rti1516e.exceptions.InvalidLookahead;
import hla.rti1516e.exceptions.InvalidObjectClassHandle;
import hla.rti1516e.exceptions.InvalidResignAction;
import hla.rti1516e.exceptions.LogicalTimeAlreadyPassed;
import hla.rti1516e.exceptions.NameNotFound;
import hla.rti1516e.exceptions.NotConnected;
import hla.rti1516e.exceptions.ObjectClassNotDefined;
import hla.rti1516e.exceptions.ObjectClassNotPublished;
import hla.rti1516e.exceptions.ObjectInstanceNameInUse;
import hla.rti1516e.exceptions.ObjectInstanceNameNotReserved;
import hla.rti1516e.exceptions.ObjectInstanceNotKnown;
import hla.rti1516e.exceptions.OwnershipAcquisitionPending;
import hla.rti1516e.exceptions.RTIexception;
import hla.rti1516e.exceptions.RTIinternalError;
import hla.rti1516e.exceptions.RequestForTimeConstrainedPending;
import hla.rti1516e.exceptions.RequestForTimeRegulationPending;
import hla.rti1516e.exceptions.RestoreInProgress;
import hla.rti1516e.exceptions.SaveInProgress;
import hla.rti1516e.exceptions.TimeConstrainedAlreadyEnabled;
import hla.rti1516e.exceptions.TimeRegulationAlreadyEnabled;
import hla.rti1516e.exceptions.UnsupportedCallbackModel;
import hla.rti1516e.time.HLAinteger64Interval;
import hla.rti1516e.time.HLAinteger64Time;
import hla.rti1516e.time.HLAinteger64TimeFactory;
import io.github.atreia108.operations.Controller;
import io.github.atreia108.operations.model.ExecutionConfiguration;
import io.github.atreia108.operations.model.ExecutionMode;
import io.github.atreia108.operations.model.PhysicalEntity;

public class IHLAApplicationImpl extends NullFederateAmbassador implements IHLAApplication
{
	private boolean initCheckPassed = false;
	private boolean reservationSucceeded;
	private final Object reservationSemaphore = new Object();
	
	private RTIambassador ambassador;
	private HLAinteger64TimeFactory timeFactory;
	private HLAinteger64Time presentTime;
	private HLAinteger64Time lookAhead;

	private String federateName = "";
	private String federationName;

	private final List<IPhysicalEntityListener> physicalEntityListeners = new CopyOnWriteArrayList<IPhysicalEntityListener>();
	private IExecutionConfigurationListener exCOListener;

	private HLAunicodeStringCoder unicodeStringCoder;
	private HLAunicodeStringCoder callbackUnicodeStringCoder;
	private PositionVectorCoder positionVectorCoder;
	private PositionVectorCoder callbackPositionVectorCoder;
	private SpaceTimeCoordinateStateCoder stateCoder;
	private SpaceTimeCoordinateStateCoder callbackStateCoder;
	private HLAinteger64BECoder callbackInteger64BECoder;
	private ExecutionModeCoder callbackExecutionModeCoder;

	private ObjectClassHandle executionConfigurationClassHandle;
	private AttributeHandleSet executionConfigurationAttributes;
	private AttributeHandle attributeRootFrameNameHandle;
	private AttributeHandle attributeCurrentExecutionModeHandle;
	private AttributeHandle attributeNextExecutionModeHandle;
	private AttributeHandle attributeLeastCommonTimeStepHandle;

	private ObjectInstanceHandle executionConfigurationInstanceHandle;

	private InteractionClassHandle modeTransitionRequestClassHandle;

	private InteractionClassHandle cargoPickupRequestClassHandle;
	private ParameterHandle targetEntityNameParameterHandle;
	private ParameterHandle waypointParameterHandle;

	private ObjectClassHandle objectClassPhysicalEntityHandle;
	private AttributeHandleSet physicalEntityAttributes;
	private AttributeHandle attributeNameHandle;
	private AttributeHandle attributeStatusHandle;
	private AttributeHandle attributeTypeHandle;
	private AttributeHandle attributeStateHandle;

	private final PhysicalEntityMapping localPhysicalEntities = new PhysicalEntityMapping();
	private final Controller controller;

	public IHLAApplicationImpl(Controller controller)
	{
		this.controller = controller;
	}

	@Override
	public void start(String localSettingsDesignator, String fomPath, String federationName, String federateName) throws RTIinternalError, ConnectionFailed, InvalidLocalSettingsDesignator, FederationExecutionDoesNotExist, NotConnected, InconsistentFDD, ErrorReadingFDD, CouldNotOpenFDD, SaveInProgress, RestoreInProgress, FederateServiceInvocationsAreBeingReportedViaMOM, InTimeAdvancingState, RequestForTimeConstrainedPending, TimeConstrainedAlreadyEnabled, InvalidLookahead, RequestForTimeRegulationPending, TimeRegulationAlreadyEnabled, LogicalTimeAlreadyPassed, InvalidLogicalTime
	{
		RtiFactory rtiFactory = RtiFactoryFactory.getRtiFactory();
		ambassador = rtiFactory.getRtiAmbassador();
		timeFactory = LogicalTimeFactoryFactory.getLogicalTimeFactory(HLAinteger64TimeFactory.class);

		EncoderFactory encoderFactory = rtiFactory.getEncoderFactory();
		unicodeStringCoder = new HLAunicodeStringCoder(encoderFactory);
		callbackUnicodeStringCoder = new HLAunicodeStringCoder(encoderFactory);
		positionVectorCoder = new PositionVectorCoder(encoderFactory);
		callbackPositionVectorCoder = new PositionVectorCoder(encoderFactory);
		stateCoder = new SpaceTimeCoordinateStateCoder(encoderFactory);
		callbackInteger64BECoder = new HLAinteger64BECoder(encoderFactory);
		callbackExecutionModeCoder = new ExecutionModeCoder(encoderFactory);

		try
		{
			ambassador.connect(this, CallbackModel.HLA_IMMEDIATE, localSettingsDesignator);
		}
		catch (AlreadyConnected ignored)
		{
		}
		catch (UnsupportedCallbackModel e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (CallNotAllowedFromWithinCallback e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}

		this.federationName = federationName;
		try
		{
			ambassador.destroyFederationExecution(federationName);
		}
		catch (FederatesCurrentlyJoined ignored)
		{
		}
		catch (FederationExecutionDoesNotExist ignored)
		{
		}

		File fddFile = new File(fomPath);
		URL url = null;

		try
		{
			url = fddFile.toURI().toURL();
		}
		catch (MalformedURLException ignored)
		{
		}

		try
		{
			ambassador.createFederationExecution(federationName, url);
		}
		catch (FederationExecutionAlreadyExists e)
		{
		}

		try
		{
			boolean joined = false;
			// String federateNameSuffix = "";
			// int federateNameIndex = 1;
			while (!joined)
			{
				try
				{
					// ambassador.joinFederationExecution(federateName + federateNameSuffix,
					// "MiningStation", federationName, new URL[] { url });
					this.federateName = federateName;
					ambassador.joinFederationExecution(this.federateName, "MiningStation", federationName, new URL[] { url });
					joined = true;
				}
				catch (FederateNameAlreadyInUse e)
				{
					// federateNameSuffix = "-" + federateNameIndex++;
					// Early exit because there's another mining station federate already.
					return;
				}
			}
		}
		catch (FederateAlreadyExecutionMember ignored)
		{
		}
		catch (CouldNotCreateLogicalTimeFactory e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (FederationExecutionDoesNotExist e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (CallNotAllowedFromWithinCallback e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}

		try
		{
			getHandles();

			subscribeExecutionConfiguration();
			ExecutionLatch.enable();

			publishModeTransitionRequest();

			publishPhysicalEntity();
			subscribePhysicalEntity();
			publishInteractions();

			ambassador.enableTimeConstrained();
			ExecutionLatch.enable();

			ambassador.enableTimeRegulation(calculateLookAheadInterval());
			ExecutionLatch.enable();

			lookAhead = timeFactory.makeTime(controller.getExCO().getLeastCommonTimeStep());
			ambassador.timeAdvanceRequest(calculateLogicalTimeBoundary());
			ExecutionLatch.enable();
		}
		catch (FederateNotExecutionMember e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	@Override
	public void stop() throws RTIinternalError
	{
		try
		{
			try
			{
				ambassador.resignFederationExecution(ResignAction.CANCEL_THEN_DELETE_THEN_DIVEST);
			}
			catch (FederateNotExecutionMember ignored)
			{
			}
			catch (FederateOwnsAttributes e)
			{
				throw new RTIinternalError("HlaInterfaceFailure", e);
			}
			catch (OwnershipAcquisitionPending e)
			{
				throw new RTIinternalError("HlaInterfaceFailure", e);
			}
			catch (CallNotAllowedFromWithinCallback e)
			{
				throw new RTIinternalError("HlaInterfaceFailure", e);
			}
			catch (InvalidResignAction e)
			{
				throw new RTIinternalError("HlaInterfaceFailure", e);
			}

			if (federationName != null)
			{
				try
				{
					ambassador.destroyFederationExecution(federationName);
				}
				catch (FederatesCurrentlyJoined ignored)
				{
				}
				catch (FederationExecutionDoesNotExist ignored)
				{
				}
			}

			try
			{
				ambassador.disconnect();
			}
			catch (FederateIsExecutionMember e)
			{
				throw new RTIinternalError("HlaInterfaceFailure", e);
			}
			catch (CallNotAllowedFromWithinCallback e)
			{
				throw new RTIinternalError("HlaInterfaceFailure", e);
			}
		}
		catch (NotConnected ignored)
		{
		}
	}

	private void getHandles() throws RTIinternalError, FederateNotExecutionMember, NotConnected
	{
		try
		{
			executionConfigurationClassHandle = ambassador.getObjectClassHandle("HLAobjectRoot.ExecutionConfiguration");
			attributeRootFrameNameHandle = ambassador.getAttributeHandle(executionConfigurationClassHandle, "least_common_time_step");
			attributeCurrentExecutionModeHandle = ambassador.getAttributeHandle(executionConfigurationClassHandle, "current_execution_mode");
			attributeNextExecutionModeHandle = ambassador.getAttributeHandle(executionConfigurationClassHandle, "next_execution_mode");
			attributeLeastCommonTimeStepHandle = ambassador.getAttributeHandle(executionConfigurationClassHandle, "least_common_time_step");

			objectClassPhysicalEntityHandle = ambassador.getObjectClassHandle("HLAobjectRoot.PhysicalEntity");
			attributeNameHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "name");
			attributeStatusHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "status");
			attributeTypeHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "type");
			attributeStateHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "state");

			modeTransitionRequestClassHandle = ambassador.getInteractionClassHandle("HLAinteractionRoot.ModeTransitionRequest");

			cargoPickupRequestClassHandle = ambassador.getInteractionClassHandle("HLAinteractionRoot.CargoPickupRequest");
			targetEntityNameParameterHandle = ambassador.getParameterHandle(cargoPickupRequestClassHandle, "TargetEntityName");
			waypointParameterHandle = ambassador.getParameterHandle(cargoPickupRequestClassHandle, "Waypoint");
		}
		catch (NameNotFound e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (InvalidInteractionClassHandle e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (InvalidObjectClassHandle e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	private void publishPhysicalEntity() throws FederateNotExecutionMember, NotConnected, RestoreInProgress, SaveInProgress, RTIinternalError
	{
		try
		{
			physicalEntityAttributes = ambassador.getAttributeHandleSetFactory().create();
			physicalEntityAttributes.add(attributeNameHandle);
			physicalEntityAttributes.add(attributeStatusHandle);
			physicalEntityAttributes.add(attributeTypeHandle);
			physicalEntityAttributes.add(attributeStateHandle);
			ambassador.publishObjectClassAttributes(objectClassPhysicalEntityHandle, physicalEntityAttributes);
		}
		catch (AttributeNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	private void subscribeExecutionConfiguration() throws FederateNotExecutionMember, NotConnected, RestoreInProgress, SaveInProgress, RTIinternalError
	{
		try
		{
			executionConfigurationAttributes = ambassador.getAttributeHandleSetFactory().create();
			executionConfigurationAttributes.add(attributeLeastCommonTimeStepHandle);
			executionConfigurationAttributes.add(attributeRootFrameNameHandle);
			executionConfigurationAttributes.add(attributeCurrentExecutionModeHandle);
			executionConfigurationAttributes.add(attributeNextExecutionModeHandle);
			ambassador.subscribeObjectClassAttributes(executionConfigurationClassHandle, executionConfigurationAttributes);
		}
		catch (AttributeNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	private void subscribePhysicalEntity() throws FederateNotExecutionMember, NotConnected, RestoreInProgress, SaveInProgress, RTIinternalError
	{
		try
		{
			ambassador.subscribeObjectClassAttributes(objectClassPhysicalEntityHandle, physicalEntityAttributes);
		}
		catch (AttributeNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	private void publishModeTransitionRequest() throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError
	{
		try
		{
			ambassador.publishInteractionClass(modeTransitionRequestClassHandle);
		}
		catch (InteractionClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	private void publishInteractions() throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError
	{
		try
		{
			ambassador.publishInteractionClass(cargoPickupRequestClassHandle);
		}
		catch (InteractionClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	@Override
	public void connectionLost(String faultDescription) throws FederateInternalError
	{
		System.out.println("Lost Connection because: " + faultDescription);
	}

	/*
	 * Interactions
	 */

	@Override
	public void sendCargoPickupRequest(String entityName, double[] waypoint) throws FederateNotExecutionMember, NotConnected, SaveInProgress, RestoreInProgress, RTIinternalError
	{
		try
		{
			ParameterHandleValueMap theParameters = ambassador.getParameterHandleValueMapFactory().create(1);
			theParameters.put(targetEntityNameParameterHandle, unicodeStringCoder.encode(entityName));
			theParameters.put(waypointParameterHandle, positionVectorCoder.encode(waypoint));
			ambassador.sendInteraction(cargoPickupRequestClassHandle, theParameters, null);
		}
		catch (InteractionClassNotPublished e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (InteractionParameterNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (InteractionClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	/*
	 * Objects
	 */

	@Override
	public void addPhysicalEntityListener(IPhysicalEntityListener listener)
	{
		physicalEntityListeners.add(listener);
	}

	@Override
	public void removePhysicalEntityListener(IPhysicalEntityListener listener)
	{
		physicalEntityListeners.remove(listener);
	}

	@Override
	public void addExCOListener(IExecutionConfigurationListener listener)
	{
		if (exCOListener == null)
			exCOListener = listener;
	}

	@Override
	public void removeExCOListener(IExecutionConfigurationListener listener)
	{
		if (exCOListener != null)
			listener = null;
	}

	@Override
	public void discoverObjectInstance(ObjectInstanceHandle theObject, ObjectClassHandle theObjectClass, String objectName) throws FederateInternalError
	{
		try
		{
			String className = ambassador.getObjectClassName(theObjectClass);
			if (className.equals("HLAobjectRoot.ExecutionConfiguration"))
			{
				executionConfigurationInstanceHandle = theObject;
				ExecutionConfiguration exCO = new ExecutionConfiguration();
				exCOListener.exCOAdded(controller, exCO);
				ambassador.requestAttributeValueUpdate(theObjectClass, executionConfigurationAttributes, null);
			}
			else if (className.equals("HLAobjectRoot.PhysicalEntity"))
			{
				PhysicalEntity physicalEntity = new PhysicalEntity();
				synchronized (localPhysicalEntities)
				{
					localPhysicalEntities.put(theObject, physicalEntity.getIdentifier());
				}
				for (IPhysicalEntityListener listener : physicalEntityListeners)
					listener.physicalEntityAdded(physicalEntity, true);

				controller.addPhysicalEntity(physicalEntity, true);
				ambassador.requestAttributeValueUpdate(theObjectClass, physicalEntityAttributes, null);
			}
			else
			{
				System.out.println("Instance of an unsupported object class \"" + className + "\" discovered");
			}
		}
		catch (InvalidObjectClassHandle | FederateNotExecutionMember | NotConnected | RTIinternalError | AttributeNotDefined | ObjectClassNotDefined | SaveInProgress | RestoreInProgress e)
		{
			e.printStackTrace();
		}
	}

	@Override
	public void discoverObjectInstance(ObjectInstanceHandle theObject, ObjectClassHandle theObjectClass, String objectName, FederateHandle producingFederate) throws FederateInternalError
	{
		discoverObjectInstance(theObject, theObjectClass, objectName);
	}

	@Override
	public void reflectAttributeValues(ObjectInstanceHandle theObject, AttributeHandleValueMap theAttributes, byte[] userSuppliedTag, OrderType sentOrdering, TransportationTypeHandle theTransport, SupplementalReflectInfo reflectInfo) throws FederateInternalError
	{
		reflectAttributeValues(theObject, theAttributes);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void reflectAttributeValues(ObjectInstanceHandle theObject, AttributeHandleValueMap theAttributes, byte[] userSuppliedTag, OrderType sentOrdering, TransportationTypeHandle theTransport, LogicalTime theTime, OrderType receivedOrdering, SupplementalReflectInfo reflectInfo) throws FederateInternalError
	{
		reflectAttributeValues(theObject, theAttributes);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void reflectAttributeValues(ObjectInstanceHandle theObject, AttributeHandleValueMap theAttributes, byte[] userSuppliedTag, OrderType sentOrdering, TransportationTypeHandle theTransport, LogicalTime theTime, OrderType receivedOrdering, MessageRetractionHandle retractionHandle, SupplementalReflectInfo reflectInfo) throws FederateInternalError
	{
		reflectAttributeValues(theObject, theAttributes);
	}

	private void reflectAttributeValues(ObjectInstanceHandle theObject, AttributeHandleValueMap theAttributes)
	{
		try
		{
			ObjectClassHandle classHandle = ambassador.getKnownObjectClassHandle(theObject);
			String className = ambassador.getObjectClassName(classHandle);

			if (className.equals("HLAobjectRoot.PhysicalEntity"))
			{
				String id;
				synchronized (localPhysicalEntities)
				{
					id = localPhysicalEntities.translate(theObject);
				}
				if (id != null)
				{
					if (theAttributes.containsKey(attributeNameHandle))
					{
						try
						{
							String name = callbackUnicodeStringCoder.decode(theAttributes.get(attributeNameHandle));
							for (IPhysicalEntityListener listener : physicalEntityListeners)
								listener.physicalEntityNameUpdated(id, name);
						}
						catch (DecoderException e)
						{
							System.out.println("Failed to decode the name attribute of HLAobjectRoot.PhysicalEntity");
							e.printStackTrace();
						}
					}

					if (theAttributes.containsKey(attributeStatusHandle))
					{
						try
						{
							String status = callbackUnicodeStringCoder.decode(theAttributes.get(attributeStatusHandle));
							for (IPhysicalEntityListener listener : physicalEntityListeners)
								listener.physicalEntityStatusUpdated(id, status);
						}
						catch (DecoderException e)
						{
							System.out.println("Failed to decode the status attribute of HLAobjectRoot.PhysicalEntity");
							e.printStackTrace();
						}
					}

					if (theAttributes.containsKey(attributeTypeHandle))
					{
						try
						{
							String type = callbackUnicodeStringCoder.decode(theAttributes.get(attributeTypeHandle));
							for (IPhysicalEntityListener listener : physicalEntityListeners)
								listener.physicalEntityTypeUpdated(id, type);
						}
						catch (DecoderException e)
						{
							System.out.println("Failed to decode the type attribute of HLAobjectRoot.PhysicalEntity");
							e.printStackTrace();
						}
					}

					if (theAttributes.containsKey(attributeStateHandle))
					{
						try
						{
							double[] position = callbackPositionVectorCoder.decode(theAttributes.get(attributeStateHandle));
							for (IPhysicalEntityListener listener : physicalEntityListeners)
								listener.physicalEntityPositionUpdated(id, position);
						}
						catch (DecoderException e)
						{
							System.out.println("Failed to decode the state attribute of HLAobjectRoot.PhysicalEntity");
							e.printStackTrace();
						}
					}
				}
			}
			else if (className.equals("HLAobjectRoot.ExecutionConfiguration"))
			{
				if (theAttributes.containsKey(attributeRootFrameNameHandle))
				{
					try
					{
						String rootFrameName = callbackUnicodeStringCoder.decode(theAttributes.get(attributeRootFrameNameHandle));
						exCOListener.exCORootFrameName(controller.getExCO(), rootFrameName);
					}
					catch (DecoderException e)
					{
						System.out.println("Failed to decode the root_frame_name attribute of HLAobjectRoot.ExecutionConfiguration");
						e.printStackTrace();
					}
				}

				if (theAttributes.containsKey(attributeCurrentExecutionModeHandle))
				{
					try
					{
						ExecutionMode currentExecutionMode = callbackExecutionModeCoder.decode(theAttributes.get(attributeCurrentExecutionModeHandle));
						exCOListener.exCOCurrentExecutionModeUpdated(controller.getExCO(), currentExecutionMode);
					}
					catch (DecoderException e)
					{
						System.out.println("Failed to decode the current_execution_mode attribute of HLAobjectRoot.ExecutionConfiguration");
						e.printStackTrace();
					}
				}

				if (theAttributes.containsKey(attributeNextExecutionModeHandle))
				{
					try
					{
						ExecutionMode nextExecutionMode = callbackExecutionModeCoder.decode(theAttributes.get(attributeNextExecutionModeHandle));
						exCOListener.exCONextExecutionModeUpdated(controller.getExCO(), nextExecutionMode);
					}
					catch (DecoderException e)
					{
						System.out.println("Failed to decode the next_execution_mode attribute of HLAobjectRoot.ExecutionConfiguration");
						e.printStackTrace();
					}
				}

				if (theAttributes.containsKey(attributeLeastCommonTimeStepHandle))
				{
					try
					{
						long leastCommonTimeStep = callbackInteger64BECoder.decode(theAttributes.get(attributeLeastCommonTimeStepHandle));
						exCOListener.exCOLeastCommonTimeStepUpdated(controller.getExCO(), leastCommonTimeStep);
					}
					catch (DecoderException e)
					{
						System.out.println("Failed to decode the least_common_time_step attribute of HLAobjectRoot.ExecutionConfiguration");
						e.printStackTrace();
					}
				}

				if (!initCheckPassed)
				{
					initCheckPassed = true;
					ExecutionLatch.disable();
				}
			}
			else
				System.out.println("Received reflect for unknown entity");
		}
		catch (ObjectInstanceNotKnown | FederateNotExecutionMember | NotConnected | RTIinternalError | InvalidObjectClassHandle e)
		{
			e.printStackTrace();
		}
	}

	@Override
	public void removeObjectInstance(ObjectInstanceHandle theObject, byte[] userSuppliedTag, OrderType sentOrdering, SupplementalRemoveInfo removeInfo) throws FederateInternalError
	{
		removeObjectInstance(theObject);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void removeObjectInstance(ObjectInstanceHandle theObject, byte[] userSuppliedTag, OrderType sentOrdering, LogicalTime theTime, OrderType receivedOrdering, SupplementalRemoveInfo removeInfo) throws FederateInternalError
	{
		removeObjectInstance(theObject);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void removeObjectInstance(ObjectInstanceHandle theObject, byte[] userSuppliedTag, OrderType sentOrdering, LogicalTime theTime, OrderType receivedOrdering, MessageRetractionHandle retractionHandle, SupplementalRemoveInfo removeInfo) throws FederateInternalError
	{
		removeObjectInstance(theObject);
	}

	private void removeObjectInstance(ObjectInstanceHandle theObject)
	{
		String id = null;
		synchronized (localPhysicalEntities)
		{
			id = localPhysicalEntities.translate(theObject);
			localPhysicalEntities.remove(theObject);
		}
		if (id != null)
		{
			for (IPhysicalEntityListener listener : physicalEntityListeners)
				listener.physicalEntityRemoved(id);
		}
		else
		{
			try
			{
				ambassador.getObjectInstanceName(executionConfigurationInstanceHandle);
				// Do nothing.
			}
			catch (RTIexception e) {
				// We know ExCO was deleted.
				exCOListener.exCORemoved(controller.getExCO());
			}
		}
	}

	@Override
	public void createPhysicalEntity(PhysicalEntity physicalEntity, String name) throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError
	{
		try
		{
			synchronized (reservationSemaphore)
			{
				ambassador.reserveObjectInstanceName(name);
				waitForReservation();
			}
			if (!reservationSucceeded)
			{
				System.out.println("Unable to reserve name " + name);
				return;
			}
			
			ObjectInstanceHandle physicalEntityHandle = ambassador.registerObjectInstance(objectClassPhysicalEntityHandle, name);
			localPhysicalEntities.put(physicalEntityHandle, physicalEntity.getIdentifier());
			controller.addPhysicalEntity(physicalEntity, false);
			
			AttributeHandleValueMap attributeMap = ambassador.getAttributeHandleValueMapFactory().create(4);
			attributeMap.put(attributeNameHandle, unicodeStringCoder.encode(physicalEntity.getName()));
			attributeMap.put(attributeTypeHandle, unicodeStringCoder.encode(physicalEntity.getType()));
			attributeMap.put(attributeStatusHandle, unicodeStringCoder.encode(physicalEntity.getStatus()));
			attributeMap.put(attributeStateHandle, stateCoder.encode(physicalEntity.getPosition()));
			ambassador.updateAttributeValues(physicalEntityHandle, attributeMap, null);
		}
		catch (ObjectClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectInstanceNotKnown e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (AttributeNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (AttributeNotOwned e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectClassNotPublished e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectInstanceNameInUse e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectInstanceNameNotReserved e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (IllegalName e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}
	
	private void waitForReservation()
	{
		try
		{
			reservationSemaphore.wait();
		}
		catch (InterruptedException e) {}
	}

	@Override
	public void removePhysicalEntity(PhysicalEntity physicalEntity) throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError
	{
		try
		{
			ambassador.deleteObjectInstance(localPhysicalEntities.translate(physicalEntity.getIdentifier()), null);
		}
		catch (DeletePrivilegeNotHeld e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectInstanceNotKnown e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}

		localPhysicalEntities.remove(physicalEntity.getIdentifier());
	}

	@Override
	public void updatePhysicalEntity(PhysicalEntity physicalEntity) throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError
	{
		try
		{
			AttributeHandleValueMap attributeMap = ambassador.getAttributeHandleValueMapFactory().create(4);
			attributeMap.put(attributeNameHandle, unicodeStringCoder.encode(physicalEntity.getName()));
			attributeMap.put(attributeTypeHandle, unicodeStringCoder.encode(physicalEntity.getType()));
			attributeMap.put(attributeStatusHandle, unicodeStringCoder.encode(physicalEntity.getStatus()));
			attributeMap.put(attributeStateHandle, stateCoder.encode(physicalEntity.getPosition()));
			
			ambassador.updateAttributeValues(localPhysicalEntities.translate(physicalEntity.getIdentifier()), attributeMap, null);
		}
		catch (AttributeNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (ObjectInstanceNotKnown e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
		catch (AttributeNotOwned e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	@Override
	public void provideAttributeValueUpdate(ObjectInstanceHandle theObject, AttributeHandleSet theAttributes, byte[] userSuppliedTag) throws FederateInternalError
	{
		String id = localPhysicalEntities.translate(theObject);
		if (id != null)
		{
			PhysicalEntity physicalEntity = controller.getPhysicalEntity(id);
			if (physicalEntity != null)
			{
				try
				{
					AttributeHandleValueMap attributeMap = ambassador.getAttributeHandleValueMapFactory().create(4);

					attributeMap.put(attributeNameHandle, callbackUnicodeStringCoder.encode(physicalEntity.getName()));
					attributeMap.put(attributeTypeHandle, callbackUnicodeStringCoder.encode(physicalEntity.getType()));
					attributeMap.put(attributeStatusHandle, callbackUnicodeStringCoder.encode(physicalEntity.getStatus()));
					attributeMap.put(attributeStateHandle, callbackStateCoder.encode(physicalEntity.getPosition()));

					ambassador.updateAttributeValues(theObject, attributeMap, null);
				}
				catch (RTIexception e)
				{
					System.out.println("Could not provide PhysicalEntity update");
					e.printStackTrace();
				}
			}
		}
	}
	
	@Override
	public void objectInstanceNameReservationFailed(String objectName) throws FederateInternalError
	{
		reservationSucceeded = false;
		synchronized (reservationSemaphore)
		{
			reservationSemaphore.notify();
		}
	}
	
	@Override
	public void objectInstanceNameReservationSucceeded(String objectName) throws FederateInternalError
	{
		reservationSucceeded = true;
		synchronized (reservationSemaphore)
		{
			reservationSemaphore.notify();
		}
	}

	/*
	 * Time management
	 */

	@SuppressWarnings("rawtypes")
	@Override
	public void timeAdvanceGrant(LogicalTime theTime) throws FederateInternalError
	{
		presentTime = (HLAinteger64Time) theTime;
		ExecutionLatch.disable();
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void timeConstrainedEnabled(LogicalTime time) throws FederateInternalError
	{
		ExecutionLatch.disable();
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void timeRegulationEnabled(LogicalTime time) throws FederateInternalError
	{
		ExecutionLatch.disable();
	}

	private HLAinteger64Time calculateLogicalTimeBoundary() throws SaveInProgress, RestoreInProgress, FederateNotExecutionMember, NotConnected, RTIinternalError
	{
		TimeQueryReturn galtQuery = ambassador.queryGALT();
		HLAinteger64Time galt = (HLAinteger64Time) galtQuery.time;
		long leastCommonTimeStep = controller.getExCO().getLeastCommonTimeStep();

		long hltb = (long) ((Math.floor(galt.getValue() / leastCommonTimeStep) + 1) * leastCommonTimeStep);
		HLAinteger64Time logicalTimeBoundary = timeFactory.makeTime(hltb);

		return logicalTimeBoundary;
	}

	private HLAinteger64Interval calculateLookAheadInterval()
	{
		long leastCommonTimeStep = controller.getExCO().getLeastCommonTimeStep();
		return timeFactory.makeInterval(leastCommonTimeStep);
	}

	@Override
	public void advanceTime() throws LogicalTimeAlreadyPassed, InvalidLogicalTime, InTimeAdvancingState, RequestForTimeRegulationPending, RequestForTimeConstrainedPending, SaveInProgress, RestoreInProgress, FederateNotExecutionMember, NotConnected, RTIinternalError
	{
		long present = presentTime.getValue();
		long step = lookAhead.getValue();
		long future = present + step;

		HLAinteger64Time futureTime = timeFactory.makeTime(future);
		ambassador.timeAdvanceRequest(futureTime);
		ExecutionLatch.enable();
	}
}
