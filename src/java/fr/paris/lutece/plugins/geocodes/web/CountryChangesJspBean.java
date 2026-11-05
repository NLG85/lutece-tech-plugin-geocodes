package fr.paris.lutece.plugins.geocodes.web;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;

import fr.paris.lutece.plugins.geocodes.business.Country;
import fr.paris.lutece.plugins.geocodes.business.CountryChanges;
import fr.paris.lutece.plugins.geocodes.business.CountryChangesHome;
import fr.paris.lutece.plugins.geocodes.business.CountryGroup;
import fr.paris.lutece.plugins.geocodes.business.CountryHome;
import fr.paris.lutece.plugins.geocodes.business.GeocodesChangesStatusEnum;
import fr.paris.lutece.portal.util.mvc.admin.annotations.Controller;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.util.html.AbstractPaginator;

@Controller( controllerJsp = "ManageCountryChanges.jsp", controllerPath = "jsp/admin/plugins/geocodes/", right = "GEOCODES_MANAGEMENT" )
public class CountryChangesJspBean extends AbstractManageGeoCodesJspBean <String, CountryGroup>
{

    // Templates
    private static final String TEMPLATE_MANAGE_COUNTRY_CHANGES = "/admin/plugins/geocodes/manage_country_changes.html";

    // Views
    private static final String VIEW_MANAGE_COUNTRY_CHANGES = "manageCountryChanges";

    //Actions
    private static final String ACTION_APPLY_COUNTRY_CHANGES = "applyCountryChanges";
    private static final String ACTION_DENY_COUNTRY_CHANGES = "denyCountryChanges";
    private static final String ACTION_APPLY_NEW_COUNTRY = "applyNewCountry";
    private static final String ACTION_DENY_NEW_COUNTRY = "denyNewCountry";

    // Properties for page titles
    private static final String PROPERTY_PAGE_TITLE_MANAGE_COUNTRY_CHANGES = "geocodes.manage_country_changes.pageTitle";
    private static final String PROPERTY_TITLE_MANAGE_COUNTRY_CHANGES = "geocodes.manage_country_changes.title";
    private static final String PROPERTY_PAGE_TAB = "countryChanges";
    private static final String PROPERTY_PAGE_SEARCH = "ManageCountryChanges";

    // Markers
    private static final String MARK_COUNTRY_LIST = "country_group_list";
    private static final String MARK_PAGE_TITLE = "page_title";
    private static final String MARK_PAGE_TAB = "page_tab";
    private static final String MARK_PAGE = "page";
    private static final String MARK_STATUS_LIST = "status_list";
    private static final String MARK_STATUS_SEARCH = "status_search";

    private static final String JSP_MANAGE_COUNTRY_CHANGES = "jsp/admin/plugins/geocodes/ManageCountryChanges.jsp";

    private List<String> _listCountryCodesChanges = new ArrayList<>();
    private String _status;

    @View( value = VIEW_MANAGE_COUNTRY_CHANGES, defaultView = true )
    public String getManageCountryChanges( HttpServletRequest request )
    {
        final Map<String, String> queryParameters = this.getQueryParameters( request );
        final String countryLabel = queryParameters.get( QUERY_PARAM_INSEE_COUNTRY_LABEL );
        final String countryCode = queryParameters.get( QUERY_PARAM_INSEE_COUNTRY_CODE );
        _status = (queryParameters.get( QUERY_PARAM_STATUS_SEARCH ) == null ? GeocodesChangesStatusEnum.PENDING.name() : queryParameters.get( QUERY_PARAM_STATUS_SEARCH ) );
        final boolean approximate = Boolean.parseBoolean( queryParameters.get( QUERY_PARAM_APPROXIMATE ) );

        if ( request.getParameter( AbstractPaginator.PARAMETER_PAGE_INDEX ) == null || _listCountryCodesChanges.isEmpty( ) )
        {
            _listCountryCodesChanges = CountryChangesHome.getAllCountriesWithChanges( this.cleanLabel( countryLabel ), countryCode, approximate, _status );
        }

        final Map<String, Object> model = getPaginatedListModel( request, MARK_COUNTRY_LIST, _listCountryCodesChanges, JSP_MANAGE_COUNTRY_CHANGES, null,
                null, this.cleanLabel( countryLabel ), countryCode, null, approximate );

        model.put(MARK_PAGE_TITLE, "#i18n{"+PROPERTY_TITLE_MANAGE_COUNTRY_CHANGES+"}");
        model.put(MARK_PAGE_TAB, PROPERTY_PAGE_TAB);
        model.put(MARK_PAGE, PROPERTY_PAGE_SEARCH);
        model.put(MARK_STATUS_SEARCH, _status);
        model.put(MARK_STATUS_LIST, Arrays.stream(GeocodesChangesStatusEnum.values()).collect(Collectors.toList()));

        return getPage( PROPERTY_PAGE_TITLE_MANAGE_COUNTRY_CHANGES, TEMPLATE_MANAGE_COUNTRY_CHANGES, model );
    }

    @Override
    List<CountryGroup> getItemsFromIds(List<String> listCountryCodesChanges)
    {
        List<CountryGroup> countryGroupList = new ArrayList<>(  );

        listCountryCodesChanges.forEach( code -> {
            CountryGroup countryGroup = new CountryGroup( );
            countryGroup.setCode( code );

            List<Country> countryList = CountryHome.getCountriesListByCode( code );
            List<CountryChanges> countryChangesList = CountryChangesHome.getChangesListByCode( code );
            countryList.forEach( country -> {
                CountryChanges countryChanges = countryChangesList.stream( )
                        .filter( c -> c.getId( ) > 0 ? c.getId( ) == country.getId( )
                                : country.getDateValidityStart( ) != null && country.getDateValidityStart( ).compareTo( c.getDateValidityStart( ) ) == 0 )
                        .findFirst( ).orElse( null );
                if ( countryChanges != null )
                {
                    country.setCountryChanges( countryChanges );
                    countryChangesList.remove( countryChanges );
                    countryGroup.setPendingChanges( countryGroup.getPendingChanges( ) + ( StringUtils.equals( countryChanges.getStatus( ), GeocodesChangesStatusEnum.PENDING.toString( ) ) ? 1 : 0 ) );
                }
            });
            countryGroup.setCountryList( countryList );

            // Remaining changes match no existing country version: they are new countries
            countryGroup.setNewCountries( countryChangesList );
            countryGroup.setPendingChanges( countryGroup.getPendingChanges( ) + (int) countryChangesList.stream( )
                    .filter( c -> StringUtils.equals( c.getStatus( ), GeocodesChangesStatusEnum.PENDING.toString( ) ) )
                    .count( ) );

            countryGroupList.add( countryGroup );
        });

        return countryGroupList;
    }

    @Action( ACTION_APPLY_COUNTRY_CHANGES )
    public String doApplyCountryModification ( HttpServletRequest request )
    {
        this.applyCountryChanges( this.getCountryChanges( request ) );

        return redirectView( request, VIEW_MANAGE_COUNTRY_CHANGES );
    }

    @Action( ACTION_DENY_COUNTRY_CHANGES )
    public String doRefuseModification ( HttpServletRequest request )
    {
        this.refuseCountryChanges( request );

        return redirectView( request, VIEW_MANAGE_COUNTRY_CHANGES );
    }

    @Action( ACTION_APPLY_NEW_COUNTRY )
    public String doApplyNewCountry ( HttpServletRequest request )
    {
        CountryChanges countryChanges = this.getCountryChanges( request );

        CountryHome.create( countryChanges );
        this.updateCountryChangesStatus( countryChanges, GeocodesChangesStatusEnum.APPLIED );

        return redirectView( request, VIEW_MANAGE_COUNTRY_CHANGES );
    }

    @Action( ACTION_DENY_NEW_COUNTRY )
    public String doDenyNewCountry ( HttpServletRequest request )
    {
        this.refuseCountryChanges( request );

        return redirectView( request, VIEW_MANAGE_COUNTRY_CHANGES );
    }
}
