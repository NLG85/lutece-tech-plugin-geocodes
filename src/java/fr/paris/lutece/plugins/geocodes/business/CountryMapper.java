package fr.paris.lutece.plugins.geocodes.business;

import java.util.Date;

public class CountryMapper
{
    public static CountryChanges countryIntoCountryChanges( Country country, String author, String status )
    {
        CountryChanges changes = new CountryChanges();
        changes.setId( country.getId( ) );
        changes.setCode( country.getCode( ) );
        changes.setValue( country.getValue( ) );
        changes.setValueMinComplete( country.getValueMinComplete( ) );
        changes.setAttached( country.isAttached( ) );
        changes.setDateValidityStart( country.getDateValidityStart( ) );
        changes.setDateValidityEnd( country.getDateValidityEnd( ) );
        changes.setDeprecated( country.isDeprecated( ) );
        changes.setDateLastUpdate( new Date( ) );
        changes.setAuthor( author );
        changes.setStatus( status );

        return changes;
    }
}
