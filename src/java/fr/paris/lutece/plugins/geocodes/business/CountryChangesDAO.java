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
import fr.paris.lutece.util.sql.DAOUtil;
import org.apache.commons.lang3.StringUtils;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * This class provides Data Access methods for CountryChanges objects: the pending changes of the countries and their history
 */
public final class CountryChangesDAO implements ICountryChangesDAO
{
    // Constants
	private static final String SQL_QUERY_INSERT_HISTORY = "INSERT INTO geocodes_country_changes ( code, value, value_min_complete, is_attached, date_validity_start, date_validity_end, deprecated, date_update, author, status, id_country ) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? ) ";
	private static final String SQL_QUERY_SELECT_HISTORY = "SELECT code, value, value_min_complete, is_attached, date_validity_start, date_validity_end, deprecated, date_update, author, status, id_country, comment FROM geocodes_country_changes ";
	private static final String SQL_QUERY_SELECT_HISTORY_BY_CODE_AND_DATE = SQL_QUERY_SELECT_HISTORY + "WHERE code = ? AND date_validity_start = ?";
	private static final String SQL_QUERY_SELECT_HISTORY_BY_CODE = SQL_QUERY_SELECT_HISTORY + "WHERE code = ? ORDER BY date_validity_start";
	private static final String SQL_QUERY_UPDATE_HISTORY = "UPDATE geocodes_country_changes SET code = ?, value = ?, value_min_complete = ?, is_attached = ?, date_validity_start = ?, date_validity_end = ?, deprecated = ?, date_update = ?, author = ?, status = ?, id_country = ?, comment = ? WHERE code = ? AND date_validity_start = ?";
	private static final String SQL_QUERY_VERIFY_CHANGE_EXISTENCE = "SELECT code FROM geocodes_country_changes WHERE code = ? AND date_validity_start = ?";
	private static final String SQL_QUERY_SEARCH_COUNTRIES_CHANGES = "SELECT DISTINCT changes.code FROM geocodes_country_changes AS changes WHERE 1=1 ";
	private static final String SQL_QUERY_INSERT_COUNTRY_HISTORY = "INSERT INTO geocodes_country_history ( code, value, value_min_complete, is_attached, date_validity_start, date_validity_end, deprecated, date_update, author, status, id_country, comment ) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? ) ";
	private static final String SQL_QUERY_SELECT_COUNTRY_HISTORY = "SELECT code, value, value_min_complete, is_attached, date_validity_start, date_validity_end, deprecated, date_update, author, status, id_country, comment FROM geocodes_country_history WHERE id_country = ? OR ( code = ? AND date_validity_start = ? ) ORDER BY id_history DESC";
	private static final String SQL_FILTER_CHANGES_STATUS = "AND changes.status = ? ";
	private static final String SQL_FILTER_CHANGES_CODE = "AND changes.code = ? ";
	private static final String SQL_FILTER_CHANGES_LABEL_APPROXIMATE = "AND ( UPPER( changes.value ) LIKE ? OR UPPER( changes.value_min_complete ) LIKE ? ) ";
	private static final String SQL_FILTER_CHANGES_LABEL_EXACT = "AND ( UPPER( changes.value ) = ? OR UPPER( changes.value_min_complete ) = ? ) ";
	private static final String SQL_ORDER_BY_CODE = "ORDER BY changes.code";

	/**
	 * {@inheritDoc }
	 */
	@Override
	public void addCountryChanges(Country country, String author, Date dateUpdate, String status, Plugin plugin )
	{
		try( DAOUtil daoUtil = new DAOUtil( SQL_QUERY_INSERT_HISTORY, plugin ) )
		{
			int nIndex = 1;
			daoUtil.setString( nIndex++ , country.getCode( ) );
			daoUtil.setString( nIndex++ , country.getValue( ) );
			daoUtil.setString( nIndex++ , StringUtils.defaultString( country.getValueMinComplete( ) ) );
			daoUtil.setBoolean( nIndex++ , country.isAttached( ) );
			daoUtil.setDate( nIndex++ , new java.sql.Date( country.getDateValidityStart( ).getTime( ) ) );
			daoUtil.setDate( nIndex++ , new java.sql.Date( country.getDateValidityEnd( ).getTime( ) ) );
			daoUtil.setBoolean( nIndex++, country.isDeprecated( ) );
			daoUtil.setDate( nIndex++, new java.sql.Date( dateUpdate.getTime() ));
			daoUtil.setString( nIndex++ , author );
			daoUtil.setString( nIndex++ , status );
			setIdCountry( daoUtil, nIndex, country.getId( ) );

			daoUtil.executeUpdate( );
		}
	}

	/**
	 * {@inheritDoc }
	 */
	@Override
	public List<String> searchCountriesChanges(Plugin plugin, String countryLabel, String countryCode, boolean approximateSearch, String status)
	{
		final StringBuilder sql = new StringBuilder( SQL_QUERY_SEARCH_COUNTRIES_CHANGES );
		final List<String> listParameters = new ArrayList<>( );

		if ( StringUtils.isNotBlank( status ) )
		{
			sql.append( SQL_FILTER_CHANGES_STATUS );
			listParameters.add( status );
		}
		if ( StringUtils.isNotBlank( countryCode ) )
		{
			sql.append( SQL_FILTER_CHANGES_CODE );
			listParameters.add( countryCode );
		}
		if ( StringUtils.isNotBlank( countryLabel ) )
		{
			final String strLabel = StringUtils.toRootUpperCase( approximateSearch ? "%" + countryLabel.replace( " ", "%" ) + "%" : countryLabel );
			sql.append( approximateSearch ? SQL_FILTER_CHANGES_LABEL_APPROXIMATE : SQL_FILTER_CHANGES_LABEL_EXACT );
			listParameters.add( strLabel );
			listParameters.add( strLabel );
		}
		sql.append( SQL_ORDER_BY_CODE );

		List<String> codeList = new ArrayList<>(  );
		try( DAOUtil daoUtil = new DAOUtil( sql.toString( ), plugin ) )
		{
			int nIndex = 1;
			for ( String strParameter : listParameters )
			{
				daoUtil.setString( nIndex++, strParameter );
			}

			daoUtil.executeQuery(  );

			while ( daoUtil.next(  ) )
			{
				codeList.add( daoUtil.getString( 1 ) );
			}

			return codeList;
		}
	}

	/**
	 * {@inheritDoc }
	 */
	@Override
	public CountryChanges selectCountryChangesByCodeAndDate(String code, Date date, Plugin plugin )
	{
		try( DAOUtil daoUtil = new DAOUtil( SQL_QUERY_SELECT_HISTORY_BY_CODE_AND_DATE, plugin ) )
		{
			daoUtil.setString( 1 , code );
			daoUtil.setDate( 2 , new java.sql.Date( date.getTime( ) ) );

			daoUtil.executeQuery(  );

			if ( daoUtil.next(  ) )
			{
				return dataToCountryChanges( daoUtil );
			}

			return null;
		}
	}

	/**
	 * {@inheritDoc }
	 */
	@Override
	public List<CountryChanges> selectCountryChangesListByCode(String code, Plugin plugin)
	{
		List<CountryChanges> countryChangesList = new ArrayList<>(  );
		try( DAOUtil daoUtil = new DAOUtil( SQL_QUERY_SELECT_HISTORY_BY_CODE, plugin ) )
		{
			daoUtil.setString( 1 , code );

			daoUtil.executeQuery(  );

			while ( daoUtil.next(  ) )
			{
				countryChangesList.add( dataToCountryChanges( daoUtil ) );
			}

			return countryChangesList;
		}
	}

	/**
	 * {@inheritDoc }
	 */
	@Override
	public CountryChanges storeChanges(CountryChanges countryChanges, Plugin plugin)
	{
		try( DAOUtil daoUtil = new DAOUtil( SQL_QUERY_UPDATE_HISTORY, plugin ) )
		{
			int nIndex = 1;

			daoUtil.setString( nIndex++ , countryChanges.getCode( ) );
			daoUtil.setString( nIndex++ , countryChanges.getValue( ) );
			daoUtil.setString( nIndex++ , StringUtils.defaultString( countryChanges.getValueMinComplete( ) ) );
			daoUtil.setBoolean( nIndex++ , countryChanges.isAttached());
			daoUtil.setDate( nIndex++, new java.sql.Date( countryChanges.getDateValidityStart( ).getTime( ) ) );
			daoUtil.setDate( nIndex++, new java.sql.Date( countryChanges.getDateValidityEnd( ).getTime( ) ) );
			daoUtil.setBoolean( nIndex++, countryChanges.isDeprecated( ) );
			daoUtil.setDate( nIndex++, new java.sql.Date( countryChanges.getDateLastUpdate( ).getTime( ) ) );
			daoUtil.setString( nIndex++, countryChanges.getAuthor());
			daoUtil.setString( nIndex++, countryChanges.getStatus());
			setIdCountry( daoUtil, nIndex++, countryChanges.getId( ) );
			daoUtil.setString( nIndex++, countryChanges.getComment( ) );
			daoUtil.setString( nIndex++ , countryChanges.getCode( ) );
			daoUtil.setDate( nIndex, new java.sql.Date( countryChanges.getDateValidityStart( ).getTime( ) ) );

			daoUtil.executeUpdate( );
		}
		return countryChanges;
	}

	/**
	 * {@inheritDoc }
	 */
	@Override
	public boolean getChangesExistence( Country country, Plugin plugin )
	{
		try( DAOUtil daoUtil = new DAOUtil( SQL_QUERY_VERIFY_CHANGE_EXISTENCE, plugin ) )
		{
			daoUtil.setString( 1 , country.getCode( ) );
			daoUtil.setDate( 2, new java.sql.Date( country.getDateValidityStart( ).getTime( ) ) );

			daoUtil.executeQuery(  );

			return daoUtil.next( );
		}
	}

	/**
	 * {@inheritDoc }
	 */
	@Override
	public void insertCountryHistory( CountryChanges countryChanges, Plugin plugin )
	{
		try( DAOUtil daoUtil = new DAOUtil( SQL_QUERY_INSERT_COUNTRY_HISTORY, plugin ) )
		{
			int nIndex = 1;
			daoUtil.setString( nIndex++ , countryChanges.getCode( ) );
			daoUtil.setString( nIndex++ , countryChanges.getValue( ) );
			daoUtil.setString( nIndex++ , StringUtils.defaultString( countryChanges.getValueMinComplete( ) ) );
			daoUtil.setBoolean( nIndex++ , countryChanges.isAttached( ) );
			daoUtil.setDate( nIndex++ , new java.sql.Date( countryChanges.getDateValidityStart( ).getTime( ) ) );
			daoUtil.setDate( nIndex++ , new java.sql.Date( countryChanges.getDateValidityEnd( ).getTime( ) ) );
			daoUtil.setBoolean( nIndex++, countryChanges.isDeprecated( ) );
			daoUtil.setTimestamp( nIndex++, new Timestamp( countryChanges.getDateLastUpdate( ).getTime( ) ) );
			daoUtil.setString( nIndex++ , countryChanges.getAuthor( ) );
			daoUtil.setString( nIndex++ , countryChanges.getStatus( ) );
			setIdCountry( daoUtil, nIndex++, countryChanges.getId( ) );
			daoUtil.setString( nIndex, countryChanges.getComment( ) );

			daoUtil.executeUpdate( );
		}
	}

	/**
	 * {@inheritDoc }
	 */
	@Override
	public List<CountryChanges> selectCountryHistory( Country country, Plugin plugin )
	{
		List<CountryChanges> listHistory = new ArrayList<>( );
		try( DAOUtil daoUtil = new DAOUtil( SQL_QUERY_SELECT_COUNTRY_HISTORY, plugin ) )
		{
			daoUtil.setInt( 1 , country.getId( ) );
			daoUtil.setString( 2 , country.getCode( ) );
			daoUtil.setDate( 3 , new java.sql.Date( country.getDateValidityStart( ).getTime( ) ) );

			daoUtil.executeQuery( );

			while ( daoUtil.next( ) )
			{
				CountryChanges history = dataToCountryChanges( daoUtil );
				// History dates keep the time of the event
				history.setDateLastUpdate( daoUtil.getTimestamp( 8 ) );
				listHistory.add( history );
			}
		}
		return listHistory;
	}

	/**
	 * Build a CountryChanges from the current row of a SQL_QUERY_SELECT_HISTORY result
	 * @param daoUtil the DAOUtil positioned on the row
	 * @return the CountryChanges
	 */
	private CountryChanges dataToCountryChanges( DAOUtil daoUtil )
	{
		CountryChanges countryChanges = new CountryChanges(  );
		int nIndex = 1;

		countryChanges.setCode( daoUtil.getString( nIndex++ ) );
		countryChanges.setValue( daoUtil.getString( nIndex++ ) );
		countryChanges.setValueMinComplete( daoUtil.getString( nIndex++ ) );
		countryChanges.setAttached( daoUtil.getBoolean( nIndex++ ) );
		countryChanges.setDateValidityStart( daoUtil.getDate( nIndex++ ) );
		countryChanges.setDateValidityEnd( daoUtil.getDate( nIndex++ ) );
		countryChanges.setDeprecated( daoUtil.getBoolean( nIndex++ ) );
		countryChanges.setDateLastUpdate( daoUtil.getDate( nIndex++ ) );
		countryChanges.setAuthor( daoUtil.getString( nIndex++ ) );
		countryChanges.setStatus( daoUtil.getString( nIndex++ ) );
		countryChanges.setId( daoUtil.getInt( nIndex++ ) );
		countryChanges.setComment( daoUtil.getString( nIndex ) );

		return countryChanges;
	}

	/**
	 * Set the id of the country targeted by a change, or NULL when the change is a new country
	 * @param daoUtil the DAOUtil
	 * @param nIndex the parameter index
	 * @param nIdCountry the country id
	 */
	private void setIdCountry( DAOUtil daoUtil, int nIndex, int nIdCountry )
	{
		if ( nIdCountry > 0 )
		{
			daoUtil.setInt( nIndex, nIdCountry );
		}
		else
		{
			daoUtil.setIntNull( nIndex );
		}
	}
}
