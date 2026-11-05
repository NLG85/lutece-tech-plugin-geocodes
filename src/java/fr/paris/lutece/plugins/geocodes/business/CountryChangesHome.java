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


package fr.paris.lutece.plugins.geocodes.business;

import fr.paris.lutece.portal.service.plugin.Plugin;
import fr.paris.lutece.portal.service.plugin.PluginService;
import fr.paris.lutece.portal.service.spring.SpringContextService;

import java.util.Date;
import java.util.List;

/**
 * This class provides instances management methods for CountryChanges objects: the pending changes of the countries and their history
 */
public final class CountryChangesHome
{
    // Static variable pointed at the DAO instance
    private static ICountryChangesDAO _dao = SpringContextService.getBean( "geocodes.countryChangesDAO" );
    private static Plugin _plugin = PluginService.getPlugin( "geocodes" );

    /**
     * Private constructor - this class need not be instantiated
     */
    private CountryChangesHome(  )
    {
    }

    public static Country addCountryChanges(Country country, Date dateUpdate, String autor, String applied )
    {
        _dao.addCountryChanges( country, autor, dateUpdate, applied, _plugin );

        CountryChanges history = CountryMapper.countryIntoCountryChanges( country, autor, applied );
        history.setDateLastUpdate( dateUpdate );
        _dao.insertCountryHistory( history, _plugin );

        return country;
    }

    public static List<String> getAllCountriesWithChanges( final String countryLabel, final String countryCode, final boolean approximateSearch, final String status )
    {
        return _dao.searchCountriesChanges( _plugin, countryLabel, countryCode, approximateSearch, status );
    }

    public static CountryChanges getCountryChangesByCodeAndDate( String code, Date date )
    {
        return _dao.selectCountryChangesByCodeAndDate( code, date, _plugin );
    }

    public static List<CountryChanges> getChangesListByCode( String code )
    {
        return _dao.selectCountryChangesListByCode( code, _plugin );
    }

    public static boolean getChangesExistence( Country country )
    {
        return _dao.getChangesExistence( country, _plugin );
    }

    /**
     * Load the history of a country version, most recent first
     * @param country the country
     * @return the history entries
     */
    public static List<CountryChanges> getCountryHistory( Country country )
    {
        return _dao.selectCountryHistory( country, _plugin );
    }

    public static CountryChanges updateChanges(CountryChanges history )
    {
        _dao.storeChanges( history, _plugin );
        _dao.insertCountryHistory( history, _plugin );

        return history;
    }
}
