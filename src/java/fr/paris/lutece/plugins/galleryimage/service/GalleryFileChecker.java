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

import java.util.function.BiPredicate;

import org.apache.commons.lang3.StringUtils;

import fr.paris.lutece.plugins.galleryimage.business.Gallery;
import fr.paris.lutece.plugins.galleryimage.business.GalleryHome;
import fr.paris.lutece.plugins.galleryimage.business.Image;
import fr.paris.lutece.plugins.galleryimage.business.ImageHome;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

/**
 * Tells whether a file is an image of a gallery (code of the gallery, key of the file). Used by the gallery questions of
 * plugin-genericattributes, which look this bean up by its name: a posted value must be an image of the gallery of the question. The
 * contract is a JDK type so that neither plugin depends on the other.
 */
@ApplicationScoped
@Named( GalleryFileChecker.BEAN_NAME )
public class GalleryFileChecker implements BiPredicate<String, String>
{
    /** Name of the bean, looked up by plugin-genericattributes */
    public static final String BEAN_NAME = "galleryimage.galleryFileChecker";

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean test( String strCodeGallery, String strFileKey )
    {
        if ( StringUtils.isBlank( strCodeGallery ) || !StringUtils.isNumeric( strFileKey ) )
        {
            return false;
        }

        Gallery gallery = GalleryHome.findByCodeGallery( strCodeGallery );

        if ( gallery == null )
        {
            return false;
        }

        for ( Integer nIdImage : ImageHome.getIdsListLinkedToGallery( gallery.getIdGallery( ) ) )
        {
            Image image = ImageHome.find( nIdImage );

            if ( ( image != null ) && strFileKey.equals( String.valueOf( image.getIdFile( ) ) ) )
            {
                return true;
            }
        }

        return false;
    }
}
