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

import java.util.function.BiFunction;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import fr.paris.lutece.plugins.galleryimage.business.Gallery;
import fr.paris.lutece.plugins.galleryimage.business.GalleryHome;
import fr.paris.lutece.plugins.galleryimage.business.Image;
import fr.paris.lutece.plugins.galleryimage.business.ImageHome;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Gives the name of the file store provider that holds an image of a gallery (code of the gallery, key of the file), or null when the
 * file is not an image of that gallery. Used by the gallery questions of plugin-genericattributes, which look this bean up by its name
 * to read the image chosen by the user: the answer is given for the images of the gallery only, never for another file. The contract
 * is a JDK type so that neither plugin depends on the other.
 */
@ApplicationScoped
@Named( GalleryFileOrigin.BEAN_NAME )
public class GalleryFileOrigin implements BiFunction<String, String, String>
{
    /** Name of the bean, looked up by plugin-genericattributes */
    public static final String BEAN_NAME = "galleryimage.galleryFileOrigin";

    @Inject
    private GalleryFileService _galleryFileService;

    /**
     * {@inheritDoc}
     */
    @Override
    public String apply( String strCodeGallery, String strFileKey )
    {
        Image image = findImage( strCodeGallery, strFileKey );

        return ( image != null ) ? _galleryFileService.getProviderName( image ) : null;
    }

    /**
     * Find the image of a gallery from the key of its file
     * 
     * @param strCodeGallery
     *            the code of the gallery
     * @param strFileKey
     *            the key of the file
     * @return the image, or null if the gallery does not exist or has no image with this file
     */
    static Image findImage( String strCodeGallery, String strFileKey )
    {
        if ( StringUtils.isBlank( strCodeGallery ) || !StringUtils.isNumeric( strFileKey ) )
        {
            return null;
        }

        int nIdFile = NumberUtils.toInt( strFileKey, -1 );
        Gallery gallery = ( nIdFile >= 0 ) ? GalleryHome.findByCodeGallery( strCodeGallery ) : null;

        return ( gallery != null ) ? ImageHome.findByGalleryAndFile( gallery.getIdGallery( ), nIdFile ) : null;
    }
}
