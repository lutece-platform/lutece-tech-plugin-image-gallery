/*
 * Copyright (c) 2002-2022, City of Paris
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

import java.security.SecureRandom;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.galleryimage.business.Gallery;
import fr.paris.lutece.plugins.galleryimage.business.GalleryHome;
import fr.paris.lutece.plugins.galleryimage.business.GalleryImage;
import fr.paris.lutece.plugins.galleryimage.business.GalleryImageHome;
import fr.paris.lutece.plugins.galleryimage.business.Image;
import fr.paris.lutece.plugins.galleryimage.business.ImageHome;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * The checker used by the gallery questions accepts the files of the images of the gallery only
 */
public class GalleryFileCheckerTest extends LuteceTestCase
{
    @Inject
    @Named( GalleryFileChecker.BEAN_NAME )
    private GalleryFileChecker _checker;

    @Test
    public void testFilesOfTheGalleryOnly( )
    {
        int nIdFile = 900000 + new SecureRandom( ).nextInt( 99999 );
        String strCode = "junitgal" + nIdFile;
        Gallery gallery = new Gallery( );
        gallery.setLabel( strCode );
        gallery.setGalleryImageType( "carousel" );
        GalleryHome.create( gallery );
        gallery.setCodeGallery( strCode );
        GalleryHome.update( gallery );
        Image image = new Image( );
        image.setTitle( strCode );
        image.setDescription( strCode );
        image.setIdFile( nIdFile );
        image.setIdGallery( gallery.getIdGallery( ) );
        ImageHome.create( image );
        GalleryImage link = new GalleryImage( );
        link.setIdGallery( gallery.getIdGallery( ) );
        link.setIdImage( image.getIdImage( ) );
        GalleryImageHome.create( link );
        try
        {
            assertTrue( _checker.test( strCode, String.valueOf( nIdFile ) ), "image of the gallery" );
            assertFalse( _checker.test( strCode, String.valueOf( nIdFile + 1 ) ), "other file" );
            assertFalse( _checker.test( strCode + "x", String.valueOf( nIdFile ) ), "unknown gallery" );
            assertFalse( _checker.test( strCode, "abc" ), "not a number" );
            assertFalse( _checker.test( null, String.valueOf( nIdFile ) ), "no gallery" );
        }
        finally
        {
            GalleryImageHome.removeByGalleryId( gallery.getIdGallery( ) );
            ImageHome.remove( image.getIdImage( ) );
            GalleryHome.remove( gallery.getIdGallery( ) );
        }
    }
}
