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
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE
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
package fr.paris.lutece.plugins.galleryimage.web;

import java.util.Locale;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.galleryimage.business.Image;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.test.mocks.MockHttpServletRequest;

/**
 * The form of an image gives its title and its description; the image itself, its file and the provider of its file are not fields of
 * the form.
 */
public class ManageImagePopulateTest extends LuteceTestCase
{
    @Test
    public void testTheRequestDoesNotChangeTheFileOfTheImage( )
    {
        Image image = new Image( );
        image.setIdImage( 12 );
        image.setIdFile( 34 );
        image.setFileOrigin( "providerOfTheImage" );
        image.setTitle( "before" );

        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( "title", "after" );
        request.addParameter( "id_image", "98" );
        request.addParameter( "id_file", "99" );
        request.addParameter( "file_origin", "otherProvider" );
        request.addParameter( "idFile", "99" );
        request.addParameter( "fileOrigin", "otherProvider" );

        ManageImageJspBean.populateKeepingFile( image, request, Locale.FRENCH );

        assertEquals( "after", image.getTitle( ) );
        assertEquals( 12, image.getIdImage( ) );
        assertEquals( 34, image.getIdFile( ) );
        assertEquals( "providerOfTheImage", image.getFileOrigin( ) );
    }
}
