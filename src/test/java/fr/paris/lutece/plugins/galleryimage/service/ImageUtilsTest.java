/*
 * Copyright (c) 2002-2025, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.galleryimage.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.galleryimage.util.ImageUtils;

/**
 * An image is never saved with an empty file
 */
public class ImageUtilsTest
{
    private static byte [ ] png( int nType ) throws IOException
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream( );
        ImageIO.write( new BufferedImage( 40, 20, nType ), "png", output );
        return output.toByteArray( );
    }

    /**
     * The transparent part becomes white: the JPG format has no transparency
     */
    @Test
    public void testTransparentImage( ) throws IOException
    {
        BufferedImage image = ImageIO.read( new ByteArrayInputStream( ImageUtils.getImageOutputStream( png( BufferedImage.TYPE_INT_ARGB ), null ).toByteArray( ) ) );
        assertNotNull( image );
        assertEquals( 40, image.getWidth( ) );
        assertEquals( 0xFFFFFFFF, image.getRGB( 5, 5 ) );
    }

    @Test
    public void testResizedImage( ) throws IOException
    {
        for ( int nType : new int [ ] { BufferedImage.TYPE_INT_RGB, BufferedImage.TYPE_INT_ARGB } )
        {
            assertEquals( 10, ImageIO.read( new ByteArrayInputStream( ImageUtils.getImageOutputStream( png( nType ), "10" ).toByteArray( ) ) ).getWidth( ) );
        }
    }

    @Test
    public void testNotAnImage( )
    {
        assertThrows( IOException.class, ( ) -> ImageUtils.getImageOutputStream( "text".getBytes( ), null ) );
        assertThrows( IOException.class, ( ) -> ImageUtils.getImageOutputStream( png( BufferedImage.TYPE_INT_RGB ), "0" ) );
        assertThrows( IOException.class, ( ) -> ImageUtils.getImageOutputStream( png( BufferedImage.TYPE_INT_RGB ), "wide" ) );
    }
}
