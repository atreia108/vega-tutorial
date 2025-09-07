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
import hla.rti1516e.TransportationTypeHandle;
import hla.rti1516e.encoding.DecoderException;
import hla.rti1516e.encoding.EncoderFactory;
import hla.rti1516e.exceptions.AlreadyConnected;
import hla.rti1516e.exceptions.AttributeNotDefined;
import hla.rti1516e.exceptions.CallNotAllowedFromWithinCallback;
import hla.rti1516e.exceptions.ConnectionFailed;
import hla.rti1516e.exceptions.CouldNotCreateLogicalTimeFactory;
import hla.rti1516e.exceptions.CouldNotOpenFDD;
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
import hla.rti1516e.exceptions.InconsistentFDD;
import hla.rti1516e.exceptions.InteractionClassNotDefined;
import hla.rti1516e.exceptions.InvalidInteractionClassHandle;
import hla.rti1516e.exceptions.InvalidLocalSettingsDesignator;
import hla.rti1516e.exceptions.InvalidObjectClassHandle;
import hla.rti1516e.exceptions.InvalidResignAction;
import hla.rti1516e.exceptions.NameNotFound;
import hla.rti1516e.exceptions.NotConnected;
import hla.rti1516e.exceptions.ObjectClassNotDefined;
import hla.rti1516e.exceptions.OwnershipAcquisitionPending;
import hla.rti1516e.exceptions.RTIinternalError;
import hla.rti1516e.exceptions.RestoreInProgress;
import hla.rti1516e.exceptions.SaveInProgress;
import hla.rti1516e.exceptions.UnsupportedCallbackModel;
import io.github.atreia108.mapviewer.model.PhysicalEntity;
import io.github.atreia108.mapviewer.model.PhysicalEntityMapping;

public class IHLAApplicationImpl extends NullFederateAmbassador implements IHLAApplication
{
	private RTIambassador ambassador;

	private String federationName;

	private final List<IInteractionListener> listeners = new CopyOnWriteArrayList<IInteractionListener>();

	private final List<IPhysicalEntityListener> physicalEntityListeners = new CopyOnWriteArrayList<IPhysicalEntityListener>();

	private HLAunicodeStringCoder callbackUnicodeStringCoder;
	private CargoAmountInt32Coder callbackCargoAmountInt32Coder;
	private PositionVectorCoder callbackPositionVectorCoder;

	private InteractionClassHandle cargoUpdateInteractionClassHandle;
	private ParameterHandle entityNameParameterHandle;
	private ParameterHandle amountParameterHandle;

	private ObjectClassHandle objectClassPhysicalEntityHandle;
	private AttributeHandleSet attributeSetPhysicalEntityHandle;
	private AttributeHandle attributeNameHandle;
	private AttributeHandle attributeTypeHandle;
	private AttributeHandle attributeStatusHandle;
	private AttributeHandle attributeStateHandle;

	private final PhysicalEntityMapping localPhysicalEntities = new PhysicalEntityMapping();

	public IHLAApplicationImpl()
	{
	}

	@Override
	public void start(String localSettingsDesignator, String fomPath, String federationName, String federateName) throws RestoreInProgress, SaveInProgress, NotConnected, FederateServiceInvocationsAreBeingReportedViaMOM, RTIinternalError, ConnectionFailed, InvalidLocalSettingsDesignator, ErrorReadingFDD, CouldNotOpenFDD, InconsistentFDD
	{
		RtiFactory rtiFactory = RtiFactoryFactory.getRtiFactory();
		ambassador = rtiFactory.getRtiAmbassador();

		EncoderFactory encoderFactory = rtiFactory.getEncoderFactory();
		callbackUnicodeStringCoder = new HLAunicodeStringCoder(encoderFactory);
		callbackCargoAmountInt32Coder = new CargoAmountInt32Coder(encoderFactory);
		callbackPositionVectorCoder = new PositionVectorCoder(encoderFactory);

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
			this.federationName = federationName;
		}
		catch (FederationExecutionAlreadyExists e)
		{
		}

		try
		{
			boolean joined = false;
			String tmpFederateName = federateName;
			int federateNameIndex = 1;
			while (!joined)
			{

				try
				{
					ambassador.joinFederationExecution(tmpFederateName, "MapViewer", federationName, new URL[] { url });
					joined = true;
				}
				catch (FederateNameAlreadyInUse e)
				{
					tmpFederateName += "-" + federateNameIndex++;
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

			subscribeInteractions();

			subscribePhysicalEntity();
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
				throw new RTIinternalError("HLA interface failure", e);
			}
			catch (OwnershipAcquisitionPending e)
			{
				throw new RTIinternalError("HLA interface failure", e);
			}
			catch (CallNotAllowedFromWithinCallback e)
			{
				throw new RTIinternalError("HLA interface failure", e);
			}
			catch (InvalidResignAction e)
			{
				throw new RTIinternalError("HLA interface failure", e);
			}

			if (this.federationName != null)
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
				throw new RTIinternalError("HLA interface failure", e);
			}
			catch (CallNotAllowedFromWithinCallback e)
			{
				throw new RTIinternalError("HLA interface failure", e);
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
			objectClassPhysicalEntityHandle = ambassador.getObjectClassHandle("HLAobjectRoot.PhysicalEntity");
			attributeNameHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "name");
			attributeStatusHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "status");
			attributeTypeHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "type");
			attributeStateHandle = ambassador.getAttributeHandle(objectClassPhysicalEntityHandle, "state");

			cargoUpdateInteractionClassHandle = ambassador.getInteractionClassHandle("HLAinteractionRoot.CargoUpdate");
			entityNameParameterHandle = ambassador.getParameterHandle(cargoUpdateInteractionClassHandle, "EntityName");
			amountParameterHandle = ambassador.getParameterHandle(cargoUpdateInteractionClassHandle, "Amount");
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

	private void subscribePhysicalEntity() throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError
	{
		try
		{
			attributeSetPhysicalEntityHandle = ambassador.getAttributeHandleSetFactory().create();
			attributeSetPhysicalEntityHandle.add(attributeNameHandle);
			attributeSetPhysicalEntityHandle.add(attributeStatusHandle);
			attributeSetPhysicalEntityHandle.add(attributeTypeHandle);
			attributeSetPhysicalEntityHandle.add(attributeStateHandle);
			ambassador.subscribeObjectClassAttributes(objectClassPhysicalEntityHandle, attributeSetPhysicalEntityHandle);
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

	private void subscribeInteractions() throws FederateNotExecutionMember, RestoreInProgress, SaveInProgress, NotConnected, RTIinternalError, FederateServiceInvocationsAreBeingReportedViaMOM
	{
		try
		{
			ambassador.subscribeInteractionClass(cargoUpdateInteractionClassHandle);
		}
		catch (InteractionClassNotDefined e)
		{
			throw new RTIinternalError("HLA interface failure", e);
		}
	}

	@Override
	public void connectionLost(String faultDescription) throws FederateInternalError
	{
		System.out.println("Lost connection because: " + faultDescription);
	}

	/*
	 * Interactions
	 */
	@Override
	public void addInteractionListener(IInteractionListener listener)
	{
		listeners.add(listener);
	}

	@Override
	public void removeInteractionListener(IInteractionListener listener)
	{
		listeners.remove(listener);
	}

	@Override
	public void receiveInteraction(InteractionClassHandle interactionClass, ParameterHandleValueMap theParameters, byte[] userSuppliedTag, OrderType sentOrdering, TransportationTypeHandle theTransport, SupplementalReceiveInfo receiveInfo) throws FederateInternalError
	{
		receiveInteraction(interactionClass, theParameters);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void receiveInteraction(InteractionClassHandle interactionClass, ParameterHandleValueMap theParameters, byte[] userSuppliedTag, OrderType sentOrdering, TransportationTypeHandle theTransport, LogicalTime theTime, OrderType receivedOrdering, SupplementalReceiveInfo receiveInfo) throws FederateInternalError
	{
		receiveInteraction(interactionClass, theParameters);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void receiveInteraction(InteractionClassHandle interactionClass, ParameterHandleValueMap theParameters, byte[] userSuppliedTag, OrderType sentOrdering, TransportationTypeHandle theTransport, LogicalTime theTime, OrderType receivedOrdering, MessageRetractionHandle retractionHandle, SupplementalReceiveInfo receiveInfo) throws FederateInternalError
	{
		receiveInteraction(interactionClass, theParameters);
	}

	private void receiveInteraction(InteractionClassHandle interactionClass, ParameterHandleValueMap theParameters)
	{
		if (interactionClass.equals(cargoUpdateInteractionClassHandle))
		{
			try
			{
				String entityName = callbackUnicodeStringCoder.decode(theParameters.get(entityNameParameterHandle));
				int cargoAmount = callbackCargoAmountInt32Coder.decode(theParameters.get(amountParameterHandle));
				
				for (IInteractionListener listener : listeners)
				{
					listener.receivedCargoUpdate(entityName, cargoAmount);
				}
			}
			catch (DecoderException e)
			{
				System.out.println("Failed to decode parameters for the Cargo Update interaction");
				e.printStackTrace();
			}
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
	public void discoverObjectInstance(ObjectInstanceHandle theObject, ObjectClassHandle theObjectClass, String objectName) throws FederateInternalError
	{
		PhysicalEntity physicalEntity = new PhysicalEntity();
		synchronized (localPhysicalEntities)
		{
			localPhysicalEntities.put(theObject, physicalEntity.getIdentifier());
		}
		for (IPhysicalEntityListener listener : physicalEntityListeners)
			listener.physicalEntityAdded(physicalEntity);
		
		try
		{
			ambassador.requestAttributeValueUpdate(theObjectClass, attributeSetPhysicalEntityHandle, null);
		}
		catch (AttributeNotDefined | ObjectClassNotDefined | SaveInProgress | RestoreInProgress | FederateNotExecutionMember | NotConnected | RTIinternalError e)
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
					System.out.println("Failed to decode name attribute");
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
					System.out.println("Failed to decode status attribute");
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
					System.out.println("Failed to decode type attribute");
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
					System.out.println("Failed to decode position attribute");
					e.printStackTrace();
				}
			}
		}
		else
			System.out.println("Received reflect for unknown physical entity");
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
			if (localPhysicalEntities.hasEntity(theObject))
			{
				id = localPhysicalEntities.translate(theObject);
				localPhysicalEntities.remove(theObject);
			}
		}
		if (id != null)
		{
			for (IPhysicalEntityListener listener : physicalEntityListeners)
				listener.physicalEntityRemoved(id);
		}
	}
}
