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

import java.util.Date;
import java.util.List;

/**
 * ICountryChangesDAO Interface
 */
public interface ICountryChangesDAO
{
    /**
     * Insert a new record in the changes table.
     * @param country instance of the Country object to insert
     * @param author the author of the changes
     * @param dateUpdate the date of the changes
     * @param status the status of the changes
     * @param plugin the Plugin
     */
    void addCountryChanges(Country country, String author, Date dateUpdate, String status, Plugin plugin );

    /**
     * Search the codes of the countries having changes
     * @param plugin the Plugin
     * @param countryLabel the country label
     * @param countryCode the country code
     * @param approximateSearch true for an approximate search on the label
     * @param status the status of the changes (all status if empty)
     * @return the list of the country codes having changes
     */
    List<String> searchCountriesChanges(Plugin plugin, String countryLabel, String countryCode, boolean approximateSearch, String status);

    /**
     * Load the changes of a country version
     * @param code the country code
     * @param date the date of validity start of the country version
     * @param plugin the Plugin
     * @return the changes, null if none
     */
    CountryChanges selectCountryChangesByCodeAndDate(String code, Date date, Plugin plugin );

    /**
     * Load all the changes of a country code
     * @param code the country code
     * @param plugin the Plugin
     * @return the list of the changes
     */
    List<CountryChanges> selectCountryChangesListByCode(String code, Plugin plugin);

    /**
     * Update the changes of a country version
     * @param countryChanges The CountryChanges to update
     * @param plugin the Plugin
     * @return the updated changes
     */
    CountryChanges storeChanges(CountryChanges countryChanges, Plugin plugin);

    /**
     * Check if changes exist for a country version
     * @param country the country
     * @param plugin the Plugin
     * @return true if changes exist for the code and date of validity start of the country
     */
    boolean getChangesExistence( Country country, Plugin plugin );

    /**
     * Log a change event (proposal, application or refusal) in the history of a country
     * @param countryChanges the country changes to log
     * @param plugin the Plugin
     */
    void insertCountryHistory( CountryChanges countryChanges, Plugin plugin );

    /**
     * Load the history of a country version, most recent first
     * @param country the country
     * @param plugin the Plugin
     * @return the history entries linked to the country id or to its code and date of validity start
     */
    List<CountryChanges> selectCountryHistory( Country country, Plugin plugin );
}
