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

import fr.paris.lutece.portal.service.util.RepeatedErrorLog;
import java.util.Base64;

import org.apache.commons.lang3.StringUtils;

import fr.paris.lutece.plugins.galleryimage.business.Image;
import fr.paris.lutece.portal.business.file.File;
import fr.paris.lutece.portal.service.file.FileService;
import fr.paris.lutece.portal.service.file.FileServiceException;
import fr.paris.lutece.portal.service.file.implementation.DefaultFileStoreServiceProviderProducer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import fr.paris.lutece.portal.service.util.AppPropertiesService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Stores, reads and removes the file of an image of a gallery.
 * <p>
 * A new file is stored by the provider of the property {@value #PROPERTY_FILE_STORE_PROVIDER}, or by the default provider of lutece-core
 * when the property is empty. The name of that provider is kept with the image: the file is then always read and removed through the
 * provider it was stored with, whatever the property or the default provider have become since.
 * </p>
 */
@ApplicationScoped
public class GalleryFileService
{
    private static final Logger LOGGER = LogManager.getLogger( );
    private static final RepeatedErrorLog LOAD_ERRORS = new RepeatedErrorLog( LOGGER );
    /** Name of the file store provider of the new images; empty: the default provider of lutece-core */
    public static final String PROPERTY_FILE_STORE_PROVIDER = "galleryimage.fileStoreProvider";

    @Inject
    private FileService _fileService;

    /**
     * Get the name of the provider that stores the new images
     *
     * @return the name of the provider, never the provider of the public images
     */
    public String getStoreProviderName( )
    {
        String strName = StringUtils.trimToNull( AppPropertiesService.getProperty( PROPERTY_FILE_STORE_PROVIDER ) );

        if ( DefaultFileStoreServiceProviderProducer.PUBLIC_IMAGE_PROVIDER_NAME.equals( strName ) )
        {
            // the files of that provider are served without any check: the images of a gallery never go there
            LOGGER.error( "{}={} is refused, the images of a gallery are not public images: the default provider is used",
                    PROPERTY_FILE_STORE_PROVIDER, strName );
            strName = null;
        }

        return ( strName != null ) ? strName : _fileService.getFileStoreServiceProvider( ).getName( );
    }

    /**
     * Get the name of the provider that holds the file of an image
     *
     * @param image
     *            the image
     * @return the provider kept with the image; for an image that has none, the provider of the new images
     */
    public String getProviderName( Image image )
    {
        return StringUtils.isNotBlank( image.getFileOrigin( ) ) ? image.getFileOrigin( ) : getStoreProviderName( );
    }

    /**
     * Store a file as the file of an image: the image receives the key of the file and the name of its provider
     *
     * @param image
     *            the image
     * @param file
     *            the file
     * @throws FileServiceException
     *             if the file cannot be stored
     */
    public void store( Image image, File file ) throws FileServiceException
    {
        String strProviderName = getStoreProviderName( );

        image.setIdFile( Integer.parseInt( _fileService.getFileStoreServiceProvider( strProviderName ).storeFile( file ) ) );
        image.setFileOrigin( strProviderName );
    }

    /**
     * Read the file of an image, with its content
     *
     * @param image
     *            the image
     * @return the file, or null if its provider does not know it
     */
    public File load( Image image )
    {
        try
        {
            return _fileService.getFileStoreServiceProvider( getProviderName( image ) ).getFile( String.valueOf( image.getIdFile( ) ) );
        }
        catch( FileServiceException | RuntimeException e )
        {
            LOAD_ERRORS.error( "load." + getProviderName( image ), "Gallery image " + image.getIdImage( ) + ": unable to read the file " + image.getIdFile( ) + " with the provider "
                    + getProviderName( image ), e );

            return null;
        }
    }

    /**
     * Remove the file of an image
     *
     * @param image
     *            the image
     * @throws FileServiceException
     *             if the file cannot be removed
     */
    public void delete( Image image ) throws FileServiceException
    {
        _fileService.getFileStoreServiceProvider( getProviderName( image ) ).delete( String.valueOf( image.getIdFile( ) ) );
    }

    /**
     * Get the file of an image as a data URL
     *
     * @param image
     *            the image
     * @return the data URL, or an empty string when the file cannot be read
     */
    public String getDataUrl( Image image )
    {
        File file = load( image );

        if ( ( file == null ) || ( file.getPhysicalFile( ) == null ) || ( file.getPhysicalFile( ).getValue( ) == null ) )
        {
            return StringUtils.EMPTY;
        }

        return "data:" + file.getMimeType( ) + ";base64," + Base64.getEncoder( ).encodeToString( file.getPhysicalFile( ).getValue( ) );
    }
}
