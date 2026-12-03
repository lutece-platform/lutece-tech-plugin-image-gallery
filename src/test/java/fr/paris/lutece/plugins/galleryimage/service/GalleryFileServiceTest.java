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
package fr.paris.lutece.plugins.galleryimage.service;

import java.security.SecureRandom;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.galleryimage.business.Gallery;
import fr.paris.lutece.plugins.galleryimage.business.GalleryHome;
import fr.paris.lutece.plugins.galleryimage.business.GalleryImage;
import fr.paris.lutece.plugins.galleryimage.business.GalleryImageHome;
import fr.paris.lutece.plugins.galleryimage.business.Image;
import fr.paris.lutece.plugins.galleryimage.business.ImageHome;
import fr.paris.lutece.portal.business.file.File;
import fr.paris.lutece.portal.business.file.FileHome;
import fr.paris.lutece.portal.business.physicalfile.PhysicalFile;
import fr.paris.lutece.portal.service.file.FileService;
import fr.paris.lutece.portal.service.file.implementation.DefaultFileStoreServiceProviderProducer;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * The file of an image of a gallery is stored, read and removed through the provider kept with the image
 */
public class GalleryFileServiceTest extends LuteceTestCase
{
    private static final String DATA_URL = "data:image/png;base64,AQID";

    @Inject
    private GalleryFileService _galleryFileService;

    @Inject
    private FileService _fileService;

    @Inject
    @Named( GalleryFileOrigin.BEAN_NAME )
    private GalleryFileOrigin _galleryFileOrigin;

    private static File file( )
    {
        File file = new File( );
        file.setTitle( "junit.png" );
        file.setMimeType( "image/png" );
        PhysicalFile physicalFile = new PhysicalFile( );
        physicalFile.setValue( new byte [ ] {
                1, 2, 3
        } );
        file.setPhysicalFile( physicalFile );
        file.setSize( 3 );

        return file;
    }

    private Image storedImage( ) throws Exception
    {
        Image image = new Image( );
        // the test database does not number the images: each one gets its own id
        image.setIdImage( 900000 + new SecureRandom( ).nextInt( 99999 ) );
        image.setTitle( "junit" );
        image.setDescription( "junit" );
        _galleryFileService.store( image, file( ) );

        return ImageHome.create( image );
    }

    @Test
    public void testTheImageKeepsTheProviderOfItsFile( ) throws Exception
    {
        String strDefaultProvider = _fileService.getFileStoreServiceProvider( ).getName( );
        Image image = storedImage( );
        try
        {
            // stored by the default provider of lutece-core, and the name of the provider is kept with the image
            assertEquals( strDefaultProvider, image.getFileOrigin( ) );
            assertEquals( strDefaultProvider, FileHome.findByPrimaryKey( image.getIdFile( ) ).getOrigin( ) );
            assertEquals( strDefaultProvider, ImageHome.find( image.getIdImage( ) ).getFileOrigin( ) );

            // read through that provider: the three readings of the galleries give the content
            assertEquals( DATA_URL, ImageHome.findWihtBinary( image.getIdImage( ) ).getImageBase64( ) );
            assertEquals( DATA_URL, ImageHome.getImagesByIdsWithBinary( List.of( image.getIdImage( ) ) ).get( 0 ).getImageBase64( ) );
            assertTrue( ImageHome.getImagesListWithBinary( ).stream( )
                    .anyMatch( i -> ( i.getIdImage( ) == image.getIdImage( ) ) && DATA_URL.equals( i.getImageBase64( ) ) ) );

            // an image of a gallery is not a public image of lutece-core: its file does not get their origin
            assertNotEquals( DefaultFileStoreServiceProviderProducer.PUBLIC_IMAGE_PROVIDER_NAME, image.getFileOrigin( ) );
        }
        finally
        {
            _galleryFileService.delete( image );
            ImageHome.remove( image.getIdImage( ) );
        }

        assertNull( FileHome.findByPrimaryKey( image.getIdFile( ) ), "file removed" );
    }

    @Test
    public void testTheFileIsReadAndRemovedThroughTheProviderKeptWithTheImage( ) throws Exception
    {
        // an image whose file is held by another provider than the one that stores the new images
        String strOtherProvider = DefaultFileStoreServiceProviderProducer.PUBLIC_IMAGE_PROVIDER_NAME;
        Image image = new Image( );
        image.setIdImage( 900000 + new SecureRandom( ).nextInt( 99999 ) );
        image.setTitle( "junit" );
        image.setDescription( "junit" );
        image.setIdFile( Integer.parseInt( _fileService.getFileStoreServiceProvider( strOtherProvider ).storeFile( file( ) ) ) );
        image.setFileOrigin( strOtherProvider );
        ImageHome.create( image );
        try
        {
            assertNotEquals( strOtherProvider, _galleryFileService.getStoreProviderName( ) );
            assertEquals( strOtherProvider, _galleryFileService.getProviderName( image ) );
            assertEquals( DATA_URL, ImageHome.findWihtBinary( image.getIdImage( ) ).getImageBase64( ) );

            // the provider kept with the image is the one asked: with a wrong one the file is not read, never read through another
            image.setFileOrigin( _galleryFileService.getStoreProviderName( ) );
            assertEquals( "", _galleryFileService.getDataUrl( image ) );

            // an image stored before the provider was kept: read through the provider of the new images
            image.setFileOrigin( null );
            assertEquals( _galleryFileService.getStoreProviderName( ), _galleryFileService.getProviderName( image ) );
        }
        finally
        {
            image.setFileOrigin( strOtherProvider );
            _galleryFileService.delete( image );
            ImageHome.remove( image.getIdImage( ) );
        }

        assertNull( FileHome.findByPrimaryKey( image.getIdFile( ) ), "file removed" );
    }

    @Test
    public void testTheProviderIsGivenForTheImagesOfTheGalleryOnly( ) throws Exception
    {
        Image image = storedImage( );
        Image imageOutside = storedImage( );
        String strCode = "junitorigin" + image.getIdFile( );
        Gallery gallery = new Gallery( );
        gallery.setLabel( strCode );
        gallery.setGalleryImageType( "carousel" );
        GalleryHome.create( gallery );
        gallery.setCodeGallery( strCode );
        GalleryHome.update( gallery );
        GalleryImage link = new GalleryImage( );
        link.setIdGallery( gallery.getIdGallery( ) );
        link.setIdImage( image.getIdImage( ) );
        GalleryImageHome.create( link );
        try
        {
            assertEquals( image.getFileOrigin( ), _galleryFileOrigin.apply( strCode, String.valueOf( image.getIdFile( ) ) ), "image of the gallery" );
            assertNull( _galleryFileOrigin.apply( strCode, String.valueOf( imageOutside.getIdFile( ) ) ), "image outside the gallery" );
            assertNull( _galleryFileOrigin.apply( strCode + "x", String.valueOf( image.getIdFile( ) ) ), "unknown gallery" );
            assertNull( _galleryFileOrigin.apply( strCode, "abc" ), "not a number" );
            assertNull( _galleryFileOrigin.apply( null, String.valueOf( image.getIdFile( ) ) ), "no gallery" );
        }
        finally
        {
            GalleryImageHome.removeByGalleryId( gallery.getIdGallery( ) );
            GalleryHome.remove( gallery.getIdGallery( ) );
            for ( Image stored : List.of( image, imageOutside ) )
            {
                _galleryFileService.delete( stored );
                ImageHome.remove( stored.getIdImage( ) );
            }
        }
    }
}
