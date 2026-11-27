/*
 * Copyright (c) 2002-2023, City of Paris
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
 
package fr.paris.lutece.plugins.geocodes.web;

import fr.paris.lutece.plugins.geocodes.business.City;
import fr.paris.lutece.plugins.geocodes.business.CityChanges;
import fr.paris.lutece.plugins.geocodes.business.CityHome;
import fr.paris.lutece.plugins.geocodes.business.Country;
import fr.paris.lutece.plugins.geocodes.business.CountryChanges;
import fr.paris.lutece.plugins.geocodes.business.CountryChangesHome;
import fr.paris.lutece.plugins.geocodes.business.CountryHome;
import fr.paris.lutece.plugins.geocodes.business.GeocodesChangesStatusEnum;
import fr.paris.lutece.portal.service.util.AppException;
import fr.paris.lutece.portal.service.util.AppPropertiesService;
import fr.paris.lutece.portal.util.mvc.admin.MVCAdminJspBean;
import fr.paris.lutece.portal.web.util.LocalizedPaginator;
import fr.paris.lutece.util.html.AbstractPaginator;
import fr.paris.lutece.util.url.UrlItem;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ManageGeoCodes JSP Bean abstract class for JSP Bean
 */
public abstract class AbstractManageGeoCodesJspBean <S, T> extends MVCAdminJspBean
{
    // Rights
    public static final String RIGHT_MANAGEGEOCODES = "GEOCODES_MANAGEMENT";
    
    // Properties
    private static final String PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE = "geocodes.listItems.itemsPerPage";
    
    // Parameters
    private static final String PARAMETER_PAGE_INDEX = "page_index";
    protected static final String PARAMETER_CODE_CHANGES = "codeChanges";
    protected static final String PARAMETER_DATE_CHANGES = "dateChanges";
    protected static final String PARAMETER_COMMENT = "comment";
    private static final int COMMENT_MAX_LENGTH = 1000;

    // Errors
    private static final String ERROR_NO_COUNTRY_RETURNED = "No country returned";
    private static final String ERROR_NO_COUNTRY_CHANGES_RETURNED = "No country changes returned";
    private static final String ERROR_NO_CITY_CHANGES_RETURNED = "No city changes returned";

    // Infos
    public static final String QUERY_PARAM_INSEE_CITY_LABEL = "insee_city_label";
    public static final String QUERY_PARAM_INSEE_CITY_CODE = "insee_city";
    public static final String QUERY_PARAM_INSEE_COUNTRY_LABEL = "insee_country_label";
    public static final String QUERY_PARAM_INSEE_COUNTRY_CODE = "insee_country";
    public static final String QUERY_PARAM_INSEE_PLACE_CODE = "insee_place";
    public static final String QUERY_PARAM_APPROXIMATE = "approximate";
    public static final String QUERY_PARAM_STATUS_SEARCH = "status_search";

    // Markers
    private static final String MARK_PAGINATOR = "paginator";
    private static final String MARK_NB_ITEMS_PER_PAGE = "nb_items_per_page";

    //Variables
    private String _strCurrentPageIndex;
    private int _nItemsPerPage;

    /**
     * Return a model that contains the list and paginator infos
     * @param request The HTTP request
     * @param strBookmark The bookmark
     * @param list The list of item
     * @param strManageJsp The JSP
     * @return The model
     */
    protected <T> Map<String, Object> getPaginatedListModel( HttpServletRequest request, String strBookmark, List<S> list, String strManageJsp,
            String cityLabel, String cityCode, String countryLabel, String countryCode, String placeCode, boolean approximate )
    {
        int nDefaultItemsPerPage = AppPropertiesService.getPropertyInt( PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE, 50 );
        _strCurrentPageIndex = AbstractPaginator.getPageIndex( request, AbstractPaginator.PARAMETER_PAGE_INDEX, _strCurrentPageIndex );
        _nItemsPerPage = AbstractPaginator.getItemsPerPage( request, AbstractPaginator.PARAMETER_ITEMS_PER_PAGE, _nItemsPerPage, nDefaultItemsPerPage );

        UrlItem url = new UrlItem( strManageJsp );
        String strUrl = url.getUrl(  );

        // PAGINATOR
        LocalizedPaginator<S> paginator = new LocalizedPaginator<>( list, _nItemsPerPage, strUrl, PARAMETER_PAGE_INDEX, _strCurrentPageIndex, getLocale(  ) );

        Map<String, Object> model = getModel(  );

        model.put( QUERY_PARAM_INSEE_CITY_LABEL, cityLabel );
        model.put( QUERY_PARAM_INSEE_CITY_CODE, cityCode );
        model.put( QUERY_PARAM_INSEE_COUNTRY_LABEL, countryLabel );
        model.put( QUERY_PARAM_INSEE_COUNTRY_CODE, countryCode );
        model.put( QUERY_PARAM_INSEE_PLACE_CODE, placeCode );
        model.put( QUERY_PARAM_APPROXIMATE, approximate );
        model.put( MARK_NB_ITEMS_PER_PAGE, String.valueOf( _nItemsPerPage ) );
        model.put( MARK_PAGINATOR, paginator );
        model.put( strBookmark, getItemsFromIds ( paginator.getPageItems( ) ) );

        return model;
    }
    
    /**
     * Get Items from Ids list
     * @param <T>
     *
     * @param <S> the generic type of the Ids
     * @param <T> the generic type of the items
     * @param <S>
     * @param listIds
     * @return the populated list of items corresponding to the id List
     */
     abstract  List<T> getItemsFromIds ( List<S> listIds ) ;

    /**
     * Return the possible parameters that can be searched
     * @param request
     * @return
     */
    protected Map<String, String> getQueryParameters( final HttpServletRequest request )
    {
        final Map<String, String> parameters = new HashMap<>( );
        final String cityLabel = request.getParameter( QUERY_PARAM_INSEE_CITY_LABEL );
        if ( cityLabel != null )
        {
            parameters.put( QUERY_PARAM_INSEE_CITY_LABEL, cityLabel );
        }
        final String cityCode = request.getParameter( QUERY_PARAM_INSEE_CITY_CODE );
        if ( cityCode != null )
        {
            parameters.put( QUERY_PARAM_INSEE_CITY_CODE, cityCode );
        }
        final String countryLabel = request.getParameter( QUERY_PARAM_INSEE_COUNTRY_LABEL );
        if ( countryLabel != null )
        {
            parameters.put( QUERY_PARAM_INSEE_COUNTRY_LABEL, countryLabel );
        }
        final String countryCode = request.getParameter( QUERY_PARAM_INSEE_COUNTRY_CODE );
        if ( countryCode != null )
        {
            parameters.put( QUERY_PARAM_INSEE_COUNTRY_CODE, countryCode );
        }
        final String placeCode = request.getParameter( QUERY_PARAM_INSEE_PLACE_CODE );
        if ( placeCode != null )
        {
            parameters.put( QUERY_PARAM_INSEE_PLACE_CODE, placeCode );
        }
        final String status = request.getParameter( QUERY_PARAM_STATUS_SEARCH );
        if ( status != null )
        {
            parameters.put( QUERY_PARAM_STATUS_SEARCH, status );
        }

        if ( ObjectUtils.allNull( cityLabel, cityCode, countryLabel, countryCode, placeCode ) )
        {
            // First page loading => we set the approximate search flag to 'true'
            parameters.put( QUERY_PARAM_APPROXIMATE, "true" );
        }
        else
        {
            final String approximate = request.getParameter( QUERY_PARAM_APPROXIMATE );
            if ( approximate != null )
            {
                parameters.put( QUERY_PARAM_APPROXIMATE, approximate );
            }
        }
        return parameters;
    }

    /**
     * Clear the parameters list
     * @param request
     */
    protected void clearParameters( final HttpServletRequest request )
    {
        final String cityLabel = request.getParameter(QUERY_PARAM_INSEE_CITY_LABEL);
        if (cityLabel != null)
        {
            request.removeAttribute(QUERY_PARAM_INSEE_CITY_LABEL);
        }
        final String cityCode = request.getParameter(QUERY_PARAM_INSEE_CITY_CODE);
        if (cityCode != null)
        {
            request.removeAttribute(QUERY_PARAM_INSEE_CITY_CODE);
        }
        final String countryLabel = request.getParameter(QUERY_PARAM_INSEE_COUNTRY_LABEL);
        if (countryLabel != null)
        {
            request.removeAttribute(QUERY_PARAM_INSEE_COUNTRY_LABEL);
        }
        final String countryCode = request.getParameter(QUERY_PARAM_INSEE_COUNTRY_CODE);
        if (countryCode != null)
        {
            request.removeAttribute(QUERY_PARAM_INSEE_COUNTRY_CODE);
        }
        final String placeCode = request.getParameter(QUERY_PARAM_INSEE_PLACE_CODE);
        if (placeCode != null)
        {
            request.removeAttribute(QUERY_PARAM_INSEE_PLACE_CODE);
        }
        final String status = request.getParameter(QUERY_PARAM_STATUS_SEARCH);
        if (status != null)
        {
            request.removeAttribute(QUERY_PARAM_STATUS_SEARCH);
        }
    }

    protected String cleanLabel(String label)
    {
        if(label != null)
        {
            return StringUtils.toRootUpperCase(StringUtils.stripAccents(label.replace('-', ' ')));
        }
        else {
            return null;
        }
    }

    protected City updateCity(City city, CityChanges changes)
    {
        if(!StringUtils.equals(city.getCodeCountry(), changes.getCodeCountry()))
        {
            city.setCodeCountry( changes.getCodeCountry() );
        }
        if(!StringUtils.equals(city.getCode(), changes.getCode()))
        {
            city.setCode( changes.getCode() );
        }
        if(!StringUtils.equals(city.getValue(), changes.getValue()))
        {
            city.setValue( changes.getValue() );
        }
        if(!StringUtils.equals(city.getCodeZone(), changes.getCodeZone()))
        {
            city.setCodeZone( changes.getCodeZone() );
        }
        if(!city.getDateValidityStart().equals(changes.getDateValidityStart()))
        {
            city.setDateValidityStart( changes.getDateValidityStart() );
        }
        if(!city.getDateValidityEnd().equals(changes.getDateValidityEnd()))
        {
            city.setDateValidityEnd( changes.getDateValidityEnd() );
        }
        if(!StringUtils.equals(city.getValueMin(), changes.getValueMin()))
        {
            city.setValueMin( changes.getValueMin() );
        }
        if(!StringUtils.equals(city.getValueMinComplete(), changes.getValueMinComplete()))
        {
            city.setValueMinComplete( changes.getValueMinComplete() );
        }
        if(city.isDeprecated() != changes.isDeprecated())
        {
            city.setDeprecated( changes.isDeprecated() );
        }
        city.setDateLastUpdate( new Date( ) );

        return city;
    }

    /**
     * Get the country changes targeted by the request parameters codeChanges and dateChanges
     * @param request the HTTP request
     * @return the country changes
     */
    protected CountryChanges getCountryChanges( HttpServletRequest request )
    {
        String code = request.getParameter( PARAMETER_CODE_CHANGES );
        Date date = this.extractDate( request.getParameter( PARAMETER_DATE_CHANGES ) );
        CountryChanges countryChanges = ( date == null ) ? null : CountryChangesHome.getCountryChangesByCodeAndDate( code, date );

        if ( countryChanges == null )
        {
            throw new AppException( ERROR_NO_COUNTRY_CHANGES_RETURNED );
        }

        return countryChanges;
    }

    /**
     * Apply country changes to the existing country version and mark them as applied
     * @param countryChanges the country changes
     */
    protected void applyCountryChanges( CountryChanges countryChanges )
    {
        // A change carrying the country id may modify its start date: find the country by id first
        Country country = ( countryChanges.getId( ) > 0 )
                ? CountryHome.findByPrimaryKey( countryChanges.getId( ) ).orElse( null )
                : CountryHome.getCountryByCodeAndDate( countryChanges.getCode( ), countryChanges.getDateValidityStart( ) );

        if ( country == null )
        {
            throw new AppException( ERROR_NO_COUNTRY_RETURNED );
        }

        CountryHome.update( this.updateCountry( country, countryChanges ) );
        this.updateCountryChangesStatus( countryChanges, GeocodesChangesStatusEnum.APPLIED );
    }

    /**
     * Store the new status of country changes
     * @param countryChanges the country changes
     * @param status the new status
     */
    protected void updateCountryChangesStatus( CountryChanges countryChanges, GeocodesChangesStatusEnum status )
    {
        this.updateCountryChangesStatus( countryChanges, status, null );
    }

    /**
     * Refuse the country changes designated by the request, with the comment typed by the user
     * @param request the request
     */
    protected void refuseCountryChanges( HttpServletRequest request )
    {
        this.updateCountryChangesStatus( this.getCountryChanges( request ), GeocodesChangesStatusEnum.REFUSED, this.getRefusalComment( request ) );
    }

    /**
     * Refuse the city changes designated by the request, with the comment typed by the user
     * @param request the request
     */
    protected void refuseCityChanges( HttpServletRequest request )
    {
        String code = request.getParameter( PARAMETER_CODE_CHANGES );
        Date date = this.extractDate( request.getParameter( PARAMETER_DATE_CHANGES ) );
        CityChanges cityChanges = ( date == null ) ? null : CityHome.getCityChangesByCodeAndDate( code, date );

        if ( cityChanges == null )
        {
            throw new AppException( ERROR_NO_CITY_CHANGES_RETURNED );
        }

        cityChanges.setComment( this.getRefusalComment( request ) );
        cityChanges.setDateLastUpdate( new Date( ) );
        cityChanges.setAuthor( this.getUser( ).getEmail( ) );
        cityChanges.setStatus( GeocodesChangesStatusEnum.REFUSED.toString( ) );
        CityHome.updateChanges( cityChanges );
    }

    /**
     * Read the refusal comment typed by the user
     * @param request the request
     * @return the comment, or null if empty
     */
    private String getRefusalComment( HttpServletRequest request )
    {
        // The XSS filter of the request may have encoded the comment as HTML: store the raw text, escaping is done by the templates
        return StringUtils.left( StringUtils.trimToNull( StringEscapeUtils.unescapeHtml4( request.getParameter( PARAMETER_COMMENT ) ) ), COMMENT_MAX_LENGTH );
    }

    /**
     * Store the new status of country changes with a comment
     * @param countryChanges the country changes
     * @param status the new status
     * @param strComment the comment, may be null
     */
    protected void updateCountryChangesStatus( CountryChanges countryChanges, GeocodesChangesStatusEnum status, String strComment )
    {
        countryChanges.setComment( strComment );
        countryChanges.setDateLastUpdate( new Date( ) );
        countryChanges.setAuthor( this.getUser( ).getEmail( ) );
        countryChanges.setStatus( status.toString( ) );
        CountryChangesHome.updateChanges( countryChanges );
    }

    protected Country updateCountry(Country country, CountryChanges changes)
    {
        country.setCode( changes.getCode() );
        country.setValue( changes.getValue() );
        country.setValueMinComplete( changes.getValueMinComplete() );
        country.setAttached( changes.isAttached() );
        country.setDateValidityStart( changes.getDateValidityStart() );
        country.setDateValidityEnd( changes.getDateValidityEnd() );
        country.setDeprecated( changes.isDeprecated() );

        return country;
    }

    protected Date extractDate(String dateString)
    {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        try {
            return dateFormat.parse(dateString);
        } catch (ParseException var4) {
            return null;
        }
    }
}