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

package io.github.atreia108.mapviewer.model;

import java.awt.Color;

public class PhysicalEntity
{

	private static class ColorCreator
	{
		private int i = 0;
		private final Color[] colors = new Color[] { new Color(142, 225, 223), new Color(228, 154, 182), new Color(82, 224, 171), new Color(234, 228, 134), new Color(247, 176, 70), new Color(141, 137, 231), new Color(66, 163, 61), new Color(168, 94, 168) };
		
		Color getNextColor()
		{
			if (i == colors.length)
				i = 0;
			
			return colors[i++];
		}
	}
	
	private final static ColorCreator colorCreator = new ColorCreator();
	
	public static int entityCount = 0;

	private String identifier;

	private String name;
	private String status;
	private String type;
	private double[] position = new double[3];
	
	private int cargoAmount;
	
	// private int x = -50;
	// private int y = -50;
	
	private final Color color;

	public PhysicalEntity()
	{
		identifier = "PhysicalEntity::" + entityCount;
		entityCount++;
		this.color = colorCreator.getNextColor();
	}

	public PhysicalEntity(String name, String status, String type, double[] position, int cargoAmount)
	{
		this();
		this.name = status;
		this.type = type;
		this.position = position;
		// this.x = x;
		// this.y = y;
		this.cargoAmount = cargoAmount;
	}

	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public String getStatus()
	{
		return status;
	}

	public void setStatus(String status)
	{
		this.status = status;
	}

	public String getType()
	{
		return type;
	}

	public void setType(String type)
	{
		this.type = type;
	}

	public double[] getPosition()
	{
		return position;
	}

	public void setPosition(double[] position)
	{
		this.position[0] = position[0];
		this.position[1] = position[1];
		this.position[2] = position[2];
	}
	
	public int getX()
	{
		return (int) position[0];
	}
	
	public int getY()
	{
		return (int) position[1];
	}

	/*
	public int getX()
	{
		return x;
	}

	public void setX(int x)
	{
		this.x = x;
	}

	public int getY()
	{
		return y;
	}

	public void setY(int y)
	{
		this.y = y;
	}
	*/

	public String getIdentifier()
	{
		return identifier;
	}

	public Color getColor()
	{
		return color;
	}
	
	public int getCargoAmount()
	{
		return cargoAmount;
	}
	
	public void setCargoAmount(int cargoAmount)
	{
		this.cargoAmount = cargoAmount;
	}
}
